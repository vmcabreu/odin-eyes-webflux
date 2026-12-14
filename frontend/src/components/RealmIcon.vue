<script setup>
defineProps({
  name: { type: String, required: true },
  size: { type: [Number, String], default: 24 },
})
</script>

<template>
  <svg
    class="icon"
    :width="size"
    :height="size"
    viewBox="0 0 32 32"
    fill="none"
    aria-hidden="true"
  >
    
    <g v-if="name === 'progression' || name === 'levelup'">
      <path d="M16 2.5 L27 8.5 V19.5 L16 25.5 L5 19.5 V8.5 Z" fill="currentColor" opacity="0.16"/>
      <path d="M16 2.5 L27 8.5 V19.5 L16 25.5 L5 19.5 V8.5 Z" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M16 7 L22.2 10.4 V16.8 L16 20.2 L9.8 16.8 V10.4 Z" fill="currentColor" opacity="0.32"/>
      <path d="M16 7 L22.2 10.4 V16.8 L16 20.2 L9.8 16.8 V10.4 Z" stroke="currentColor" stroke-width="1.25" stroke-linejoin="round"/>
      <path d="M16 11.2 L18.4 12.6 V15 L16 16.4 L13.6 15 V12.6 Z" fill="currentColor"/>
      <path v-if="name === 'levelup'" d="M16 27.5 V29.5 M13.5 28.5 H18.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'maxlevel'">
      <path d="M6 12 L10 8 L16 11 L22 8 L26 12 L24 22 H8 Z" fill="currentColor" opacity="0.16"/>
      <path d="M6 12 L10 8 L16 11 L22 8 L26 12 L24 22 H8 Z" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M16 14 L18 18 H14 Z" fill="currentColor"/>
      <path d="M10 24 H22" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'dungeons' || name === 'dungeon-clear'">
      <path d="M5 28 V11.5 L16 4 L27 11.5 V28" fill="currentColor" opacity="0.12"/>
      <path d="M5 28 V11.5 L16 4 L27 11.5 V28" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round"/>
      <path d="M5 28 H27" stroke="currentColor" stroke-width="1.6"/>
      <path d="M12 28 V17.5 H20 V28" stroke="currentColor" stroke-width="1.6"/>
      <path d="M10 13.5 H22 M16 8.5 V13.5" stroke="currentColor" stroke-width="1.4"/>
      <circle cx="16" cy="15" r="1.15" fill="currentColor"/>
      <path v-if="name === 'dungeon-clear'" d="M21 19.5 L23 21.5 L27 16.5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>
    </g>

    
    <g v-else-if="name === 'raids' || name === 'boss'">
      <path d="M16 3 L28 8.2 V16.8 C28 23.2 22.2 27.6 16 29 C9.8 27.6 4 23.2 4 16.8 V8.2 Z" fill="currentColor" opacity="0.15"/>
      <path d="M16 3 L28 8.2 V16.8 C28 23.2 22.2 27.6 16 29 C9.8 27.6 4 23.2 4 16.8 V8.2 Z" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M11 13.5 H21 M16 10 V21" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      <circle v-if="name === 'boss'" cx="16" cy="16.5" r="3.2" stroke="currentColor" stroke-width="1.35"/>
    </g>

    
    <g v-else-if="name === 'wipe'">
      <path d="M6 8 H26 V24 H6 Z" fill="currentColor" opacity="0.12"/>
      <path d="M6 8 H26 V24 H6 Z" stroke="currentColor" stroke-width="1.55"/>
      <path d="M10 12 L22 20 M22 12 L10 20" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
      <path d="M8 27 H24" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'loot' || name === 'drop'">
      <path d="M5 13.5 H27 V26.5 H5 Z" fill="currentColor" opacity="0.15"/>
      <path d="M5 13.5 H27 V26.5 H5 Z" stroke="currentColor" stroke-width="1.55"/>
      <path d="M5 13.5 L8.8 7 H23.2 L27 13.5" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M5 17.5 H27" stroke="currentColor" stroke-width="1.3"/>
      <rect x="14" y="16.5" width="4" height="5" fill="currentColor"/>
      <path v-if="name === 'drop'" d="M16 3.5 L18.2 7.2 H13.8 Z" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'economy' || name === 'anomaly'">
      <circle cx="16" cy="16" r="11" fill="currentColor" opacity="0.12"/>
      <circle cx="16" cy="16" r="11" stroke="currentColor" stroke-width="1.55"/>
      <circle cx="16" cy="16" r="7.4" stroke="currentColor" stroke-width="1.2" opacity="0.75"/>
      <path d="M16 9.2 V22.8 M12.4 12 C12.4 10.4 14 9.5 16 9.5 C18.2 9.5 19.6 10.6 19.6 12.3 C19.6 16 12.4 14.7 12.4 18.4 C12.4 20.1 14 21.1 16 21.1 C18.2 21.1 19.7 20 19.7 18.2" stroke="currentColor" stroke-width="1.45" stroke-linecap="round"/>
      <path v-if="name === 'anomaly'" d="M24.5 6.5 L26 10 L29.5 8.2" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" stroke-linejoin="round"/>
    </g>

    
    <g v-else-if="name === 'pvp' || name === 'arena'">
      <path d="M7.5 4.5 L13 10.2 L10.2 22.5 L6 28.5" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M24.5 4.5 L19 10.2 L21.8 22.5 L26 28.5" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M11.2 11.5 H20.8" stroke="currentColor" stroke-width="1.55" stroke-linecap="round"/>
      <circle cx="16" cy="12.8" r="1.35" fill="currentColor"/>
      <path v-if="name === 'arena'" d="M9 29.2 H23" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'quests' || name === 'achievement'">
      <path d="M8 4.5 H20.5 L26 10 V28 H8 Z" fill="currentColor" opacity="0.12"/>
      <path d="M8 4.5 H20.5 L26 10 V28 H8 Z" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M20.5 4.5 V10 H26" stroke="currentColor" stroke-width="1.35"/>
      <path d="M12 14.5 H22 M12 18.5 H20 M12 22.5 H17.5" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      <path v-if="name === 'achievement'" d="M16 8.2 L17.1 10.8 H20 L17.7 12.5 L18.6 15.2 L16 13.7 L13.4 15.2 L14.3 12.5 L12 10.8 H14.9 Z" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'social' || name === 'guild'">
      <circle cx="11" cy="10.5" r="3.1" stroke="currentColor" stroke-width="1.5"/>
      <circle cx="21" cy="11.5" r="2.5" stroke="currentColor" stroke-width="1.5"/>
      <path d="M5 24.5 C5.4 20.2 7.8 17.8 11 17.8 C14.2 17.8 16.5 19.7 17.1 23.2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      <path d="M17.3 24.5 C17.7 21.6 19.3 19.9 21.2 19.9 C23.1 19.9 24.7 21.3 25.3 23.8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
      <path v-if="name === 'guild'" d="M16 4.5 L18 7.8 H14 Z" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'crafting' || name === 'craft'">
      <path d="M18 4.5 L27.5 14 L22.8 18.7 L13.3 9.2 Z" fill="currentColor" opacity="0.15"/>
      <path d="M18 4.5 L27.5 14 L22.8 18.7 L13.3 9.2 Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
      <path d="M13.3 9.2 L5.5 26.5 L10.2 27.7 L18 13.2" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M4.5 28 H16.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'journal' || name === 'all'">
      <path d="M7 5 H21 L26 10 V27 H7 Z" fill="currentColor" opacity="0.12"/>
      <path d="M7 5 H21 L26 10 V27 H7 Z" stroke="currentColor" stroke-width="1.55" stroke-linejoin="round"/>
      <path d="M21 5 V10 H26" stroke="currentColor" stroke-width="1.35"/>
      <path d="M11 14 H22 M11 18 H20 M11 22 H17" stroke="currentColor" stroke-width="1.4" stroke-linecap="round"/>
      <circle cx="11" cy="14" r="1" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'signal'">
      <path d="M8 18 A10 10 0 0 1 24 18" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
      <path d="M11.5 14.5 A5.5 5.5 0 0 1 20.5 14.5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
      <circle cx="16" cy="21.5" r="1.7" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'operator'">
      <circle cx="16" cy="11" r="4.1" stroke="currentColor" stroke-width="1.6"/>
      <path d="M7 26 C8 20.8 11.2 18.5 16 18.5 C20.8 18.5 24 20.8 25 26" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'open'">
      <circle cx="16" cy="16" r="10.4" stroke="currentColor" stroke-width="1.6"/>
      <path d="M16 10 V16.5 L20 19" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>
    </g>

    
    <g v-else-if="name === 'critical'">
      <path d="M16 4 L28 26 H4 Z" fill="currentColor" opacity="0.14"/>
      <path d="M16 4 L28 26 H4 Z" stroke="currentColor" stroke-width="1.6" stroke-linejoin="round"/>
      <path d="M16 12 V18" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
      <circle cx="16" cy="21.5" r="1.25" fill="currentColor"/>
    </g>

    
    <g v-else-if="name === 'ack'">
      <circle cx="16" cy="16" r="10.4" stroke="currentColor" stroke-width="1.6"/>
      <path d="M10 16.2 L14 20.2 L22 11.5" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"/>
    </g>

    
    <g v-else-if="name === 'closed'">
      <circle cx="16" cy="16" r="10.4" stroke="currentColor" stroke-width="1.6"/>
      <path d="M11 11 L21 21 M21 11 L11 21" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'total'">
      <path d="M6 9 H26 M6 16 H26 M6 23 H18" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'character'">
      <circle cx="16" cy="9.5" r="3.7" stroke="currentColor" stroke-width="1.6"/>
      <path d="M8 27 V21.5 C8 18.4 11.2 16.5 16 16.5 C20.8 16.5 24 18.4 24 21.5 V27" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
      <path d="M11 27 H21" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
    </g>

    
    <g v-else-if="name === 'bolt'">
      <path d="M18 3 L9 17 H15 L13 29 L24 13 H17 Z" fill="currentColor" opacity="0.18"/>
      <path d="M18 3 L9 17 H15 L13 29 L24 13 H17 Z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
    </g>

    
    <g v-else>
      <circle cx="16" cy="16" r="10" stroke="currentColor" stroke-width="1.6"/>
      <path d="M16 10 V16 L19.5 19" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/>
    </g>
  </svg>
</template>

<style scoped>
.icon {
  display: block;
  flex-shrink: 0;
}
</style>
