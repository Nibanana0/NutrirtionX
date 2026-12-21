<template>
  <div :class="badgeClasses" v-bind="$attrs">
    <slot />
  </div>
</template>

<script>
import { cn } from './utils.js';

const badgeVariants = {
  base: "inline-flex items-center border rounded-full px-2.5 py-0.5 text-xs font-semibold transition-colors focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2",
  variants: {
    variant: {
      default: "border-transparent bg-primary text-primary-foreground hover:bg-primary/80",
      secondary: "border-transparent bg-secondary text-secondary-foreground hover:bg-secondary/80",
      destructive: "border-transparent bg-destructive text-destructive-foreground hover:bg-destructive/80",
      outline: "text-foreground"
    }
  },
  defaultVariants: {
    variant: "default"
  }
};

export default {
  name: 'Badge',
  inheritAttrs: false,
  props: {
    variant: {
      type: String,
      default: badgeVariants.defaultVariants.variant,
      validator: (value) => Object.keys(badgeVariants.variants.variant).includes(value)
    },
    className: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    const badgeClasses = cn(
      badgeVariants.base,
      badgeVariants.variants.variant[props.variant],
      props.className
    );

    return {
      badgeClasses
    };
  }
};
</script>