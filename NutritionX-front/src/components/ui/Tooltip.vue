<template>
  <div :class="tooltipClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Tooltip',
  inheritAttrs: false,
  props: {
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const tooltipClasses = cn(
      "z-50 overflow-hidden rounded-md border bg-popover px-3 py-1.5 text-sm text-popover-foreground shadow-md animate-in fade-in-0 zoom-in-95",
      props.className
    );

    return {
      tooltipClasses
    };
  }
};
</script>