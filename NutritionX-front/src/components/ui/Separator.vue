<template>
  <div :class="separatorClasses" v-bind="$attrs" />
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Separator',
  inheritAttrs: false,
  props: {
    orientation: {
      type: String,
      default: 'horizontal',
      validator: (value) => ['horizontal', 'vertical'].includes(value)
    },
    decorative: {
      type: Boolean,
      default: false
    },
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const separatorClasses = cn(
      "shrink-0 bg-border",
      props.orientation === 'horizontal' ? "h-[1px] w-full" : "h-full w-[1px]",
      props.className
    );

    return {
      separatorClasses
    };
  }
};
</script>