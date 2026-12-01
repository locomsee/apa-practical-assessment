<script setup>
import { List } from 'lucide-vue-next'

defineProps({
  urls: { type: Array, required: true },
  loading: { type: Boolean, default: false },
  errorMessage: { type: String, default: '' },
})

const formatDate = (iso) => (iso ? new Date(iso).toLocaleString() : '')
</script>

<template>
  <div class="card">
    <h2><List :size="20" /> Shortened URLs</h2>

    <p v-if="loading" class="muted">Loading...</p>
    <p v-else-if="errorMessage" class="error" role="alert">{{ errorMessage }}</p>
    <p v-else-if="urls.length === 0" class="muted">No URLs yet. Shorten one above.</p>

    <div v-else class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Short URL</th>
            <th>Original URL</th>
            <th>Created</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in urls" :key="item.code">
            <td>
              <a :href="item.shortUrl" target="_blank" rel="noopener noreferrer">{{ item.shortUrl }}</a>
            </td>
            <td class="original" :title="item.originalUrl">{{ item.originalUrl }}</td>
            <td class="nowrap">{{ formatDate(item.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<style scoped>
.card {
  background: #fff;
  border: 1px solid var(--color-border);
  border-radius: 0.5rem;
  padding: 1rem 1.25rem;
}
.card h2 {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin: 0 0 0.75rem;
  font-size: 1.1rem;
}
.table-wrap {
  overflow-x: auto;
}
table {
  width: 100%;
  border-collapse: collapse;
}
th,
td {
  text-align: left;
  padding: 0.5rem 0.75rem;
  border-bottom: 1px solid var(--color-border);
}
th {
  color: var(--color-muted);
  font-weight: 600;
  font-size: 0.85rem;
}
.original {
  max-width: 28rem;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.nowrap {
  white-space: nowrap;
}
.error {
  color: #b91c1c;
}
</style>
