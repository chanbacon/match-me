import { useEffect, useState } from "react";
import "./Avatar.css";

type Props = {
  src?: string | null;
  alt: string;
  size?: number;
};

const DEFAULT_IMAGE = "/images/default.png";

export default function Avatar({ src, alt, size = 48 }: Props) {
  const [imageSrc, setImageSrc] = useState(src || DEFAULT_IMAGE);

  useEffect(() => {
    setImageSrc(src || DEFAULT_IMAGE);
  }, [src]);

  return (
    <img
      className="avatar"
      src={imageSrc}
      alt={alt}
      style={{ width: size, height: size }}
      onError={() => {
        if (imageSrc !== DEFAULT_IMAGE) {
          setImageSrc(DEFAULT_IMAGE);
        }
      }}
    />
  );
}
