<template>
  <BaseLayout>
    <h2>Bienvenue sur votre tableau de bord</h2>
  </BaseLayout>
</template>

<script setup>
import BaseLayout from '../components/BaseLayout.vue'
</script>


<script setup>
import { useRouter } from 'vue-router'
import { logout } from '../services/auth'

const router = useRouter()

const logoutUser = () => {
  logout()
  router.push('/')
}
</script>
