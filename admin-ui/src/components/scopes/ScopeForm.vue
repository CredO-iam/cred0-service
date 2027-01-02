<script setup>
import { ref } from 'vue'

const props = defineProps({
  scope: { type: Object, required: true },
  disabled: { type: Boolean, required: true },
})
const emit = defineEmits(['save', 'cancel'])

const name = ref(props.scope.name)
const description = ref(props.scope.description ?? '')
const fieldClass = 'mt-1 w-full rounded-md border border-current/20 px-3 py-2 text-sm'
</script>

<template>
  <form
    class="mt-4 space-y-3 rounded-lg border p-4"
    @submit.prevent="emit('save', { name, description: description || null })"
  >
    <h2 class="text-sm font-semibold">{{ props.scope.id ? 'Edit scope' : 'New scope' }}</h2>
    <label class="block text-sm">
      Scope name
      <input v-model="name" required maxlength="200" :class="fieldClass" :disabled="props.disabled">
    </label>
    <label class="block text-sm">
      Description
      <textarea v-model="description" rows="2" maxlength="500" :class="fieldClass" :disabled="props.disabled" />
    </label>
    <div class="flex gap-2">
      <button type="submit" class="rounded-md bg-blue-600 px-3 py-2 text-sm text-white" :disabled="props.disabled">
        {{ props.scope.id ? 'Save changes' : 'Create scope' }}
      </button>
      <button type="button" class="rounded-md border px-3 py-2 text-sm" :disabled="props.disabled" @click="emit('cancel')">
        Cancel
      </button>
    </div>
  </form>
</template>
