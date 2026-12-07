<template>
  <canvas ref="canvasRef" class="aurora-canvas" aria-hidden="true" />
</template>

<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'

/**
 * 动态极光背景（WebGL 着色器）。
 *
 * 移植自 Variant 分享设计里的 Three.js shader：
 * - 两条扫掠圆弧 + 噪声扰动，形成会缓慢流动的「头盔边缘」光束；
 * - 鼠标移动会产生轻微视差（lerp 0.05）；
 * - 支持深色 / 浅色两套配色，由父组件传入 theme。
 *
 * 这里用原生 WebGL 实现，避免为了一个全屏 shader 引入 three.js。
 */
const props = defineProps<{ theme: 'dark' | 'light' }>()

const canvasRef = ref<HTMLCanvasElement | null>(null)

const VERTEX_SHADER = `
attribute vec2 a_position;
void main() {
  gl_Position = vec4(a_position, 0.0, 1.0);
}
`

const FRAGMENT_SHADER = `
precision highp float;

uniform float u_time;
uniform vec2 u_resolution;
uniform vec2 u_mouse;
uniform vec3 u_colorCore;
uniform vec3 u_colorFringe;
uniform float u_isLightMode;

vec2 hash(vec2 p) {
  p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)));
  return -1.0 + 2.0 * fract(sin(p) * 43758.5453123);
}

float noise(in vec2 p) {
  const float K1 = 0.366025404;
  const float K2 = 0.211324865;
  vec2 i = floor(p + (p.x + p.y) * K1);
  vec2 a = p - i + (i.x + i.y) * K2;
  vec2 o = (a.x > a.y) ? vec2(1.0, 0.0) : vec2(0.0, 1.0);
  vec2 b = a - o + K2;
  vec2 c = a - 1.0 + 2.0 * K2;
  vec3 h = max(0.5 - vec3(dot(a, a), dot(b, b), dot(c, c)), 0.0);
  vec3 n = h * h * h * h * vec3(dot(a, hash(i + 0.0)), dot(b, hash(i + o)), dot(c, hash(i + 1.0)));
  return dot(n, vec3(70.0));
}

float sdArc(vec2 p, vec2 center, float radius, float width, float warp) {
  p.y += sin(p.x * 3.0 + u_time * 0.5) * warp;
  p.x += noise(p * 2.0 + u_time * 0.2) * (warp * 0.5);
  float d = length(p - center) - radius;
  return abs(d) - width;
}

void main() {
  vec2 uv = gl_FragCoord.xy / u_resolution.xy;
  vec2 st = uv;
  st.x *= u_resolution.x / u_resolution.y;

  vec2 mouseOffset = (u_mouse - 0.5) * 0.1;
  st += mouseOffset;

  vec2 center = vec2(0.2, 0.5);

  float d1 = sdArc(st, center, 0.8, 0.01, 0.1);
  float d2 = sdArc(st, center, 0.82, 0.04, 0.15);

  float coreGlow = exp(-d1 * 40.0);
  float fringeGlow = exp(-d2 * 15.0);

  float wash = smoothstep(1.0, -0.2, st.x) * 0.3;

  vec3 finalColor = vec3(0.0);
  finalColor += u_colorCore * coreGlow;
  finalColor += u_colorFringe * fringeGlow;
  finalColor += u_colorFringe * wash * (sin(u_time) * 0.1 + 0.9);

  float alpha = clamp(coreGlow + fringeGlow + wash, 0.0, 1.0);

  finalColor = vec3(1.0) - exp(-finalColor * 2.0);

  if (u_isLightMode > 0.5) {
    alpha = clamp((coreGlow * 1.5 + fringeGlow + wash * 0.5), 0.0, 0.6);
  }

  gl_FragColor = vec4(finalColor, alpha);
}
`

let gl: WebGLRenderingContext | null = null
let program: WebGLProgram | null = null
let raf = 0
let startedAt = 0
let disposed = false
let observer: ResizeObserver | null = null

const mouse = { x: 0.5, y: 0.5 }
const targetMouse = { x: 0.5, y: 0.5 }

const uniforms: Record<string, WebGLUniformLocation | null> = {}

function compile(type: number, source: string): WebGLShader | null {
  if (!gl) return null
  const shader = gl.createShader(type)
  if (!shader) return null
  gl.shaderSource(shader, source)
  gl.compileShader(shader)
  if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
    console.error('[AuroraCanvas] shader compile failed:', gl.getShaderInfoLog(shader))
    gl.deleteShader(shader)
    return null
  }
  return shader
}

function init() {
  const canvas = canvasRef.value
  if (!canvas) return

  gl = canvas.getContext('webgl', {
    alpha: true,
    antialias: true,
    premultipliedAlpha: false,
  }) as WebGLRenderingContext | null

  if (!gl) return

  const vertex = compile(gl.VERTEX_SHADER, VERTEX_SHADER)
  const fragment = compile(gl.FRAGMENT_SHADER, FRAGMENT_SHADER)
  if (!vertex || !fragment) return

  program = gl.createProgram()
  if (!program) return
  gl.attachShader(program, vertex)
  gl.attachShader(program, fragment)
  gl.linkProgram(program)
  if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
    console.error('[AuroraCanvas] program link failed:', gl.getProgramInfoLog(program))
    return
  }
  gl.useProgram(program)

  const buffer = gl.createBuffer()
  gl.bindBuffer(gl.ARRAY_BUFFER, buffer)
  gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW)

  const position = gl.getAttribLocation(program, 'a_position')
  gl.enableVertexAttribArray(position)
  gl.vertexAttribPointer(position, 2, gl.FLOAT, false, 0, 0)

  ;['u_time', 'u_resolution', 'u_mouse', 'u_colorCore', 'u_colorFringe', 'u_isLightMode'].forEach((name) => {
    uniforms[name] = gl!.getUniformLocation(program, name)
  })

  gl.enable(gl.BLEND)
  gl.blendFunc(gl.SRC_ALPHA, gl.ONE_MINUS_SRC_ALPHA)
  gl.clearColor(0, 0, 0, 0)

  resize()
  startedAt = performance.now()
  loop()
}

function resize() {
  const canvas = canvasRef.value
  if (!canvas || !gl) return
  const rect = canvas.getBoundingClientRect()
  const width = Math.max(1, Math.round(rect.width || window.innerWidth))
  const height = Math.max(1, Math.round(rect.height || window.innerHeight))
  const dpr = Math.min(window.devicePixelRatio || 1, 2)
  canvas.width = Math.floor(width * dpr)
  canvas.height = Math.floor(height * dpr)
  gl.viewport(0, 0, canvas.width, canvas.height)
}

function applyTheme() {
  if (!gl || !program) return
  const isLight = props.theme === 'light'
  const core = isLight ? [0.02, 0.024, 0.031] : [1, 1, 1]
  const fringe = isLight ? [0.545, 0.639, 0.8] : [0.29, 0.533, 1]
  gl.uniform3f(uniforms.u_colorCore, core[0], core[1], core[2])
  gl.uniform3f(uniforms.u_colorFringe, fringe[0], fringe[1], fringe[2])
  gl.uniform1f(uniforms.u_isLightMode, isLight ? 1 : 0)
}

function loop() {
  if (disposed || !gl || !program) return
  const now = performance.now()
  const time = (now - startedAt) / 1000

  mouse.x += (targetMouse.x - mouse.x) * 0.05
  mouse.y += (targetMouse.y - mouse.y) * 0.05

  gl.uniform1f(uniforms.u_time, time)
  gl.uniform2f(uniforms.u_resolution, gl.drawingBufferWidth, gl.drawingBufferHeight)
  gl.uniform2f(uniforms.u_mouse, mouse.x, mouse.y)
  applyTheme()

  gl.clear(gl.COLOR_BUFFER_BIT)
  gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4)
  raf = requestAnimationFrame(loop)
}

function onMouseMove(event: MouseEvent) {
  targetMouse.x = event.clientX / window.innerWidth
  targetMouse.y = 1 - event.clientY / window.innerHeight
}

function onResize() {
  resize()
}

onMounted(() => {
  init()
  window.addEventListener('mousemove', onMouseMove, { passive: true })
  window.addEventListener('resize', onResize)
  if (canvasRef.value && 'ResizeObserver' in window) {
    observer = new ResizeObserver(() => resize())
    observer.observe(canvasRef.value)
  }
  requestAnimationFrame(resize)
})

watch(
  () => props.theme,
  () => applyTheme()
)

onBeforeUnmount(() => {
  disposed = true
  cancelAnimationFrame(raf)
  window.removeEventListener('mousemove', onMouseMove)
  window.removeEventListener('resize', onResize)
  observer?.disconnect()
  observer = null
  if (gl && program) {
    gl.deleteProgram(program)
    program = null
  }
})
</script>

<style scoped>
.aurora-canvas {
  position: absolute;
  inset: 0;
  z-index: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}
</style>
