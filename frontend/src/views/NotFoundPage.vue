<script setup lang="ts">
import ErrorView from '@/views/ErrorView.vue'

import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <error-view type="not-found-page" @go-home="router.push('/')" />
</template>
