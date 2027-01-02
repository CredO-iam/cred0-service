<script setup>
const props = defineProps({
  scope: { type: Object, required: true },
  disabled: { type: Boolean, required: true },
})
const emit = defineEmits(['edit', 'delete'])
const actionClass = 'rounded-md border px-3 py-1.5 text-sm disabled:opacity-50'
</script>

<template>
  <li class="flex flex-wrap items-start justify-between gap-3 rounded-lg border p-4">
    <div class="min-w-0">
      <p class="break-all font-medium">{{ props.scope.name }}</p>
      <p v-if="props.scope.description" class="mt-1 break-words text-sm opacity-80">{{ props.scope.description }}</p>
    </div>
    <div class="flex gap-2">
      <button type="button" :class="actionClass" :disabled="props.disabled" @click="emit('edit', props.scope)">Edit</button>
      <button
        type="button"
        :class="actionClass"
        :disabled="props.disabled"
        @click="emit('delete', props.scope)"
      >
        Delete
      </button>
    </div>
  </li>
</template>
