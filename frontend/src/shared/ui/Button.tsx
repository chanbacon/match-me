import "./Button.css";

type Props = {
  children: React.ReactNode;
  variant?: "primary" | "secondary";
} & React.ButtonHTMLAttributes<HTMLButtonElement>;

export default function Button({
  children,
  variant = "primary",
  ...props
}: Props) {
  return (
    <button className={`btn btn--${variant}`} {...props}>
      {children}
    </button>
  );
}