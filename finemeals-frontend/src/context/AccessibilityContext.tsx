import { useCallback, useEffect, useMemo, useState, type ReactNode } from "react";
import { AccessibilityContext } from "../hooks/accessibilityHook";

const STORAGE_KEY = "fm-legible-font";

export function AccessibilityProvider({ children }: { readonly children: ReactNode}) {
    const [legibleFont, setLegibleFont] = useState<boolean>(() => {
        return localStorage.getItem(STORAGE_KEY) === 'true';
    });

    useEffect(() => {
        localStorage.setItem(STORAGE_KEY, String(legibleFont));
        document.body.classList.toggle('legible-font', legibleFont);
    }, [legibleFont]);

    const toggleLegibleFont = useCallback(() => {
        setLegibleFont((prev) => !prev);
    }, []);

    const value = useMemo(() => ({
        legibleFont, toggleLegibleFont
    }), [legibleFont, toggleLegibleFont]);

    return (
        <AccessibilityContext.Provider value={value}>
            {children}
        </AccessibilityContext.Provider>
    )
}