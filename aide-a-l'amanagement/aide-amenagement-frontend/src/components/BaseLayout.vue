<template>
  <div>
    <header class="header">
      <h1 class="app-title">Aide à l'Aménagement</h1>
      <div class="session-info">
        <span v-if="userEmail">Connecté : {{ userEmail }}</span>
        <button @click="handleLogout">Déconnexion</button>
      </div>
    </header>

    <main>
      <slot />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { logout } from '../services/auth'
import { ref, onMounted } from 'vue'

const userEmail = ref('')
const router = useRouter()

onMounted(() => {
  // Affiche l'email ou autre info de session (à adapter selon ton token)
  const email = localStorage.getItem('userEmail')
  userEmail.value = email
})

const handleLogout = () => {
  logout()
  router.push('/')
}
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background-color: #1f2937;
  color: white;
}

.app-title {
  font-size: 1.5rem;
}

.session-info {
  display: flex;
  align-items: center;
  gap: 1rem;
}

main {
  padding: 2rem;
}
</style>
