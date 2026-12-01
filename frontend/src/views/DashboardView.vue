<script setup>
import { onMounted, ref } from 'vue'
import { Activity, CircleAlert, CircleCheck } from 'lucide-vue-next'
import { getHealth } from '@/services/api'

const status = ref('loading')
const errorMessage = ref('')

onMounted(async () => {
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
    <h1>Dashboard</h1>
    <p class="muted">Placeholder dashboard. Features will be added once requirements are provided.</p>

    <div class="card">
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
