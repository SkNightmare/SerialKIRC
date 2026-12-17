/**
 * Détecte si l'application s'exécute sur mobile (Android / iOS via Tauri)
 * ou sur un écran tactile étroit.
 */
export function isMobile() {
    if (window.__TAURI_MOBILE__ === true) return true;
    const currentPlatform = window.__TAURI_INTERNALS__?.metadata?.currentPlatform
                         || window.__TAURI_METADATA__?.currentPlatform;
    if (currentPlatform === 'android' || currentPlatform === 'ios') return true;

    const ua = (navigator.userAgent || navigator.vendor || window.opera || "").toLowerCase();
    if (/android|iphone|ipad|ipod|mobile|windows phone/i.test(ua)) return true;

    if (window.matchMedia && window.matchMedia('(max-width: 768px)').matches && ('ontouchstart' in window || navigator.maxTouchPoints > 0)) {
        return true;
    }

    return false;
}

export function detectPlatform() {
    return isMobile() ? 'mobile' : 'desktop';
}
