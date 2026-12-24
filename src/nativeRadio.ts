// Android-only bridge; regular browsers retain the existing HTML audio player.
import { Capacitor, registerPlugin, type PluginListenerHandle } from '@capacitor/core'

export interface RadioState {
  playing: boolean
  requested: boolean
  buffering: boolean
  volume: number
}

type NativeTrack = { artist: string; title: string; playedAt: number; isMusic: boolean }

interface RadioPlugin {
  play(): Promise<RadioState>
  pause(): Promise<RadioState>
  status(): Promise<RadioState>
  history(): Promise<{ tracks: NativeTrack[]; current: NativeTrack | null }>
  setAudio(options: { volume: number; speed: number }): Promise<RadioState>
  addListener(event: 'state', listener: (state: RadioState) => void): Promise<PluginListenerHandle>
}

export const isNativeRadio = Capacitor.getPlatform() === 'android'
export const nativeRadio = registerPlugin<RadioPlugin>('PraiseRadio')
