<script setup>
import { ref } from 'vue'
import { Check, Copy, Link } from 'lucide-vue-next'
import { createShortUrl } from '@/services/api'

const emit = defineEmits(['created'])

const url = ref('')
const loading = ref(false)
const errorMessage = ref('')
const result = ref(null)
const copied = ref(false)

const isHttpUrl = (value) => {
  try {
    const parsed = new URL(value)
    return parsed.protocol === 'http:' || parsed.protocol === 'https:'
  } catch {
    return false
  }
}

async function submit() {
  errorMessage.value = ''
  result.value = null
  copied.value = false

  const value = url.value.trim()
  if (!isHttpUrl(value)) {
    errorMessage.value = 'Enter a valid http:// or https:// URL'
    return
  }

  loading.value = true
  try {
    result.value = await createShortUrl(value)
    url.value = ''
    emit('created', result.value)
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    loading.value = false
  }
}

async function copy() {
  try {
    await navigator.clipboard.writeText(result.value.shortUrl)
    copied.value = true
    setTimeout(() => (copied.value = false), 1500)
  } catch {
    errorMessage.value = 'Could not copy to clipboard'
  }
}
</script>

<template>
  <div class="card">
    <h2><Link :size="20" /> Shorten a URL</h2>
    <form class="form" @submit.prevent="submit">
      <input
        v-model="url"
        type="text"
        placeholder="https://example.com/some/long/path"
        aria-label="URL to shorten"
        :disabled="loading"
      />
      <button type="submit" :disabled="loading || !url.trim()">
        {{ loading ? 'Shortening...' : 'Shorten' }}
      </button>
    </form>

    <p v-if="errorMessage" class="error" role="alert">{{ errorMessage }}</p>

    <div v-if="result" class="result">
      <a :href="result.shortUrl" target="_blank" rel="noopener noreferrer">{{ result.shortUrl }}</a>
      <button type="button" class="icon-btn" :aria-label="copied ? 'Copied' : 'Copy short URL'" @click="copy">
        <Check v-if="copied" :size="16" />
        <Copy v-else :size="16" />
      </button>
    </div>
  </div>
</template>

<style scoped>
.card {
  background: #fff;
  border: 1px solid var(--color-border);
  border-radius: 0.5rem;
  padding: 1rem 1.25rem;
  margin-bottom: 1.5rem;
}
.card h2 {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 0.75rem;
  font-size: 1.1rem;
}
.form {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}
.form input {
  flex: 1 1 18rem;
  padding: 0.5rem 0.75rem;
  border: 1px solid var(--color-border);
  border-radius: 0.375rem;
  font: inherit;
}
button {
  padding: 0.5rem 1rem;
  border: 0;
  border-radius: 0.375rem;
  background: var(--color-primary);
  color: #fff;
  font: inherit;
  cursor: pointer;
}
button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.icon-btn {
  display: inline-flex;
  padding: 0.35rem;
  background: transparent;
  color: var(--color-primary);
  border: 1px solid var(--color-border);
}
.error {
  color: #b91c1c;
  margin: 0.75rem 0 0;
}
.result {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.75rem;
  word-break: break-all;
}
</style>
