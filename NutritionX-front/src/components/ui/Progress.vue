<template>
  <div :class="progressClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Progress',
  inheritAttrs: false,
  props: {
    value: {
      type: Number,
      default: 0
    },
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const progressClasses = cn(
      "relative h-2 w-full overflow-hidden rounded-full bg-primary/20",
      props.className
    );

    return {
      progressClasses
    };
  }
};
</script>