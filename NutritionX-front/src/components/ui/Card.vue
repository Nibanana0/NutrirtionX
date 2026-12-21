<template>
  <div v-if="$slots.default" :class="cardClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Card',
  inheritAttrs: false,
  props: {
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const cardClasses = cn(
      "bg-card text-card-foreground flex flex-col gap-6 rounded-xl border",
      props.className
    );

    return {
      cardClasses
    };
  }
};
</script>