<template>
  <button :class="switchClasses" v-bind="$attrs">
    <slot />
  </button>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Switch',
  inheritAttrs: false,
  props: {
    checked: {
      type: Boolean,
      default: false
    },
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const switchClasses = cn(
      "inline-flex h-6 w-11 shrink-0 cursor-pointer items-center rounded-full border-2 border-transparent transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50",
      props.checked ? "bg-primary" : "bg-input",
      props.className
    );

    return {
      switchClasses
    };
  }
};
</script>