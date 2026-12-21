<template>
  <label :class="labelClasses" v-bind="$attrs">
    <slot />
  </label>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Label',
  inheritAttrs: false,
  props: {
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const labelClasses = cn(
      "text-sm font-medium leading-none peer-disabled:cursor-not-allowed peer-disabled:opacity-70",
      props.className
    );

    return {
      labelClasses
    };
  }
};
</script>