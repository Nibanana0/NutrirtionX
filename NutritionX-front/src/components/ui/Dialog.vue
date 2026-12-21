<template>
  <div v-if="open" class="fixed inset-0 z-50 flex items-center justify-center">
    <div class="fixed inset-0 bg-black/50" @click="$emit('update:open', false)"></div>
    <div :class="dialogClasses" v-bind="$attrs">
      <slot />
    </div>
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Dialog',
  inheritAttrs: false,
  props: {
    open: {
      type: Boolean,
      default: false
    },
    className: {
      type: String,
      default: ''
    }
  },
  emits: ['update:open'],
  setup(props) {
    const dialogClasses = cn(
      "relative z-50 grid w-full max-w-lg gap-4 border bg-background p-6 shadow-lg duration-200 sm:rounded-lg",
      props.className
    );

    return {
      dialogClasses
    };
  }
};
</script>