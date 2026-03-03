import type { ReactNode } from "react";

type Props = {
    children: ReactNode;
};

export function QueryProvider({ children }: Props) {
    return <>{children}</>
};