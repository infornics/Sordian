"use client"

import { Switch as SwitchPrimitive } from "@base-ui/react/switch"
import { cn } from "cn"

function Switch({
  className,
  size = "default",
  ...props
}: SwitchPrimitive.Root.Props & {
  size?: "sm" | "default"
}) {
  return (
    <SwitchPrimitive.Root
      data-slot="switch"
      data-size={size}
      className={cn(
        "peer group/switch relative inline-flex shrink-0 cursor-pointer items-center rounded-full border border-transparent transition-[background-color,box-shadow] duration-200 outline-none after:absolute after:-inset-x-2 after:-inset-y-2.5 focus-visible:ring-4 focus-visible:ring-ring/25 aria-invalid:border-destructive data-[size=default]:h-7 data-[size=default]:w-12 data-[size=sm]:h-6 data-[size=sm]:w-10 data-checked:bg-primary data-unchecked:bg-foreground/20 data-disabled:cursor-not-allowed data-disabled:opacity-50",
        className
      )}
      {...props}
    >
      <SwitchPrimitive.Thumb
        data-slot="switch-thumb"
        className="pointer-events-none block rounded-full bg-white shadow-[0_1px_3px_rgb(0_0_0/.35)] ring-0 transition-transform duration-200 ease-[cubic-bezier(.2,.8,.2,1)] group-data-[size=default]/switch:size-[22px] group-data-[size=sm]/switch:size-[18px] group-data-[size=default]/switch:data-unchecked:translate-x-[3px] group-data-[size=default]/switch:data-checked:translate-x-[23px] group-data-[size=sm]/switch:data-unchecked:translate-x-[3px] group-data-[size=sm]/switch:data-checked:translate-x-[19px] group-active/switch:scale-[1.06]"
      />
    </SwitchPrimitive.Root>
  )
}

export { Switch }
