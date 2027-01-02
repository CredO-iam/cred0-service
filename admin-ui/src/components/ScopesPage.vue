<script setup>
import { onMounted, ref } from 'vue'
import { fetchAdmin } from '@/shared/adminApi'
import { getSurfaceThemeClass } from '@/shared/uiClasses'
import ScopeForm from '@/components/scopes/ScopeForm.vue'
import ScopeRow from '@/components/scopes/ScopeRow.vue'

const props = defineProps({ isDarkTheme: { type: Boolean, required: true } })

const scopes = ref([])
const editing = ref(null)
const busy = ref(false)
const loaded = ref(false)
const error = ref('')

const scopePath = (id) => '/scopes/' + encodeURIComponent(id)

const request = async (path, options) => {
  const response = await fetchAdmin(path, options)
  if (!response.ok) {
    const payload = await response.json().catch(() => null)
    throw new Error(payload?.message || 'Request failed with status ' + response.status)
  }
  return response
}

const perform = async (operation) => {
  busy.value = true
  error.value = ''
  try {
    await operation()
  } catch (failure) {
    error.value = failure.message
  } finally {
    busy.value = false
  }
}

const reload = async () => {
  const response = await request('/scopes')
  scopes.value = (await response.json()).scopes
  loaded.value = true
}

const openForm = (scope) => {
  error.value = ''
  editing.value = scope
}

const save = (values) => perform(async () => {
  const id = editing.value.id
  await request(id ? scopePath(id) : '/scopes', {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(values),
  })
  editing.value = null
  await reload()
})

const remove = (scope) => perform(async () => {
  await request(scopePath(scope.id), { method: 'DELETE' })
  await reload()
})

onMounted(() => perform(reload))
</script>

<template>
  <section class="mx-auto w-full max-w-5xl rounded-xl border p-6" :class="getSurfaceThemeClass(props.isDarkTheme)">
    <header class="flex flex-wrap items-center justify-between gap-3">
      <h1 class="text-xl font-semibold">Scopes</h1>
      <div class="flex gap-2">
        <button type="button" class="rounded-md border px-3 py-2 text-sm" :disabled="busy" @click="perform(reload)">
          Refresh
        </button>
        <button
          type="button"
          class="rounded-md bg-blue-600 px-3 py-2 text-sm font-medium text-white"
          :disabled="busy"
          @click="openForm({ id: null, name: '', description: '' })"
        >
          New scope
        </button>
      </div>
    </header>

    <p v-if="error" role="alert" class="mt-4 rounded-md border border-red-500 px-3 py-2 text-sm">{{ error }}</p>

    <ScopeForm
      v-if="editing"
      :key="editing.id ?? 'new'"
      :scope="editing"
      :disabled="busy"
      @save="save"
      @cancel="editing = null"
    />

    <p v-if="busy && !loaded" role="status" class="mt-4 text-sm">Loading scopes…</p>
    <p v-if="loaded && scopes.length === 0" class="mt-4 text-sm">No scopes found.</p>

    <ul class="mt-4 space-y-3">
      <ScopeRow
        v-for="scope in scopes"
        :key="scope.id"
        :scope="scope"
        :disabled="busy || Boolean(editing)"
        @edit="openForm"
        @delete="remove"
      />
    </ul>
  </section>
</template>
