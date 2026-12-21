<template>
  <div :class="tabsClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

export default {
  name: 'Tabs',
  inheritAttrs: false,
  props: {
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const tabsClasses = cn(
      "inline-flex h-9 items-center justify-center rounded-lg bg-muted p-1 text-muted-foreground",
      props.className
    );

    return {
      tabsClasses
    };
  }
};
</script>