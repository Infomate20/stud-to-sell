<template>
  <div>
    <h2>Inscription</h2>
    <form @submit.prevent="handleRegister">
      <input v-model="nom" placeholder="Nom" />
      <input v-model="email" placeholder="Email" />
      <input v-model="password" type="password" placeholder="Mot de passe" />
      <button type="submit">S’inscrire</button>
    </form>
    <p v-if="message">{{ message }}</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../services/auth'

const nom = ref('')
const email = ref('')
const password = ref('')
const message = ref('')
const router = useRouter()

const handleRegister = async () => {
  try {
    await register({ nom: nom.value, email: email.value, password: password.value })
    message.value = 'Inscription réussie. Vous pouvez vous connecter.'
    setTimeout(() => router.push('/'), 2000)
  } catch (err) {
    message.value = 'Échec de l’inscription.'
  }
}
</script>
