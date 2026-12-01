<script setup>
import { LayoutDashboard } from 'lucide-vue-next'
</script>

<template>
  <header class="app-header">
    <div class="container app-header__inner">
      <span class="app-header__brand">APA Assessment</span>
      <nav class="app-header__nav">
        <RouterLink to="/" class="app-header__link">
          <LayoutDashboard :size="18" />
          <span>Dashboard</span>
        </RouterLink>
      </nav>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  background: var(--color-primary);
  color: #fff;
}
.app-header__inner {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding-block: 0.75rem;
}
.app-header__brand {
  font-weight: 600;
  font-size: 1.1rem;
}
.app-header__nav {
  display: flex;
  gap: 1rem;
}
.app-header__link {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  color: #cbd5e1;
  text-decoration: none;
}
.app-header__link.router-link-exact-active,
.app-header__link:hover {
  color: #fff;
}
</style>
