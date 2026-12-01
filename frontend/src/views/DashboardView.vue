<script setup>
import { onMounted, ref } from 'vue'
import { Activity, CircleAlert, CircleCheck } from 'lucide-vue-next'
import ShortenForm from '@/components/ShortenForm.vue'
import UrlList from '@/components/UrlList.vue'
import { getHealth, getUrls } from '@/services/api'

const status = ref('loading')
const errorMessage = ref('')

const urls = ref([])
const urlsLoading = ref(true)
const urlsError = ref('')

async function loadUrls() {
  urlsError.value = ''
  try {
    urls.value = await getUrls()
  } catch (error) {
    urlsError.value = error.message
  } finally {
    urlsLoading.value = false
  }
}

onMounted(async () => {
  loadUrls()
  try {
    const health = await getHealth()
    status.value = health.status === 'UP' ? 'up' : 'down'
  } catch (error) {
    status.value = 'down'
    errorMessage.value = error.message
  }
})
</script>

<template>
  <section>
    <h1>URL Shortener</h1>

    <ShortenForm @created="loadUrls" />
    <UrlList :urls="urls" :loading="urlsLoading" :error-message="urlsError" />

    <div class="card status-card">
      <h2><Activity :size="20" /> Backend status</h2>
      <p v-if="status === 'loading'" class="muted">Checking...</p>
      <p v-else-if="status === 'up'" class="status status--up">
        <CircleCheck :size="18" /> Backend is reachable
      </p>
      <p v-else class="status status--down">
        <CircleAlert :size="18" /> Backend unreachable<span v-if="errorMessage">: {{ errorMessage }}</span>
      </p>
    </div>
  </section>
</template>

<style scoped>
.card {
  background: #fff;
  border: 1px solid var(--color-border);
  border-radius: 0.5rem;
  padding: 1rem 1.25rem;
  max-width: 28rem;
}
.status-card {
  margin-top: 1.5rem;
}
.card h2 {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 0.5rem;
  font-size: 1.1rem;
}
.status {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  margin: 0;
}
.status--up { color: #15803d; }
.status--down { color: #b91c1c; }
</style>
