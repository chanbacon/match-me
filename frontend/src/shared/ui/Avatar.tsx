import "./Avatar.css";

type Props = {
  src?: string | null;
  alt: string;
  size?: number;
};

const DEFAULT_IMAGE = "/images/default.jpg";

export default function Avatar({ src, alt, size = 48 }: Props) {
  return (
    <img
      className="avatar"
      src={src || DEFAULT_IMAGE}
      alt={alt}
      style={{ width: size, height: size }}
      onError={(e) => {
        e.currentTarget.src = DEFAULT_IMAGE;
      }}
    />
  );
}