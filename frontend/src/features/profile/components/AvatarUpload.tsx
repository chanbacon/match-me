import { useMemo, useState } from "react";

type AvatarUploadProps = {
  avatarUrl?: string;
  onUpload?: (file: File) => Promise<void>;
};

export default function AvatarUpload({
  avatarUrl,
  onUpload,
}: AvatarUploadProps) {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);

  const previewUrl = useMemo(() => {
    if (!selectedFile) return avatarUrl || "https://placehold.co/120x120";
    return URL.createObjectURL(selectedFile);
  }, [selectedFile, avatarUrl]);

  async function handleFileChange(e: React.ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;

    setSelectedFile(file);
  }

  async function handleUpload() {
    if (!selectedFile || !onUpload) return;

    try {
      setIsUploading(true);
      await onUpload(selectedFile);
      setSelectedFile(null);
    } catch (error) {
      console.error("Failed to upload avatar", error);
    } finally {
      setIsUploading(false);
    }
  }

  return (
    <div>
      <h3>Profile Picture</h3>

      <img
        src={previewUrl}
        alt="avatar"
        width={120}
        height={120}
        style={{ objectFit: "cover", borderRadius: "50%" }}
      />

      <div>
        <input type="file" accept="image/*" onChange={handleFileChange} />
      </div>

      {selectedFile && (
        <div>
          <p>{selectedFile.name}</p>
          <button type="button" onClick={handleUpload} disabled={isUploading}>
            {isUploading ? "Uploading..." : "Upload avatar"}
          </button>
        </div>
      )}
    </div>
  );
}