<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const title = computed(() => String(route.meta.title || '功能模块'));
</script>

<template>
  <div class="page-shell">
    <section class="content-panel">
      <div class="empty-state">
        <h2 class="section-title">{{ title }}</h2>
        <p class="section-subtitle">当前账号已获得该菜单权限，业务页面将在对应 Story 中接入。</p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.empty-state {
  display: grid;
  min-height: 320px;
  place-items: center;
  text-align: center;
}
</style>
