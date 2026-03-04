import type { ReactNode } from "react";

type Props = {
    children: ReactNode;
};

export function WebSocketProvider({ children }: Props) {
    return <>{children}</>;
};