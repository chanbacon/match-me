import "./Badge.css";

type Props = {
  children: React.ReactNode;
  variant?: "primary" | "secondary" | "success" | "warning";
};

export default function Badge({
  children,
  variant = "primary",
}: Props) {
  return <span className={`badge badge--${variant}`}>{children}</span>;
}