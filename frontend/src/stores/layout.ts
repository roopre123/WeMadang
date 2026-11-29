import { ref } from 'vue'
import {defineStore} from "pinia";

const STORAGE_KEY = 'wemadang.wide'

export const useLayoutStore = defineStore('layout', () =>{

    const wide = ref(loadWide())

    const panelShown = ref(false)

    function toggleWide() {
        wide.value = !wide.value
        try{
            localStorage.setItem(STORAGE_KEY, String(wide.value))
        }catch {

        }
    }

    return { wide, toggleWide, panelShown }
})

function loadWide(): boolean {
    try{
        return localStorage.getItem(STORAGE_KEY) === 'true'
    }catch {
        return false
    }
}
