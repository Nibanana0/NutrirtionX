<template>
  <div :class="avatarClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Avatar',
  inheritAttrs: false,
  props: {
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const avatarClasses = cn(
      "relative flex h-10 w-10 shrink-0 overflow-hidden rounded-full",
      props.className
    );

    return {
      avatarClasses
    };
  }
};
</script>