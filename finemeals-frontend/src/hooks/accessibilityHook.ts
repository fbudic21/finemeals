import { createContext, useContext } from "react";

interface AccessibilityContextType {
    legibleFont: boolean;
    toggleLegibleFont: () => void;
}

export const AccessibilityContext = createContext<AccessibilityContextType | undefined>(undefined);

export function useAccessibility() {
    const context = useContext(AccessibilityContext);
    if (!context) throw new Error('useAccessibility error');
    return context;
}