import { useEffect, useMemo, useState } from "react";
import Button from "../../../shared/ui/Button";
import Avatar from "../../../shared/ui/Avatar";
import "./AvatarUpload.css";

type AvatarUploadProps = {
  avatarUrl?: string | null;
  canRemove?: boolean;
  onUpload?: (file: File) => Promise<void>;
  onRemove?: () => Promise<void>;
};

export default function AvatarUpload({
  avatarUrl,
  canRemove = false,
  onUpload,
  onRemove,
}: AvatarUploadProps) {
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);
  const [isRemoving, setIsRemoving] = useState(false);

  const previewUrl = useMemo(() => {
    if (!selectedFile) return avatarUrl ?? null;
    return URL.createObjectURL(selectedFile);
  }, [selectedFile, avatarUrl]);

  useEffect(() => {
    return () => {
      if (previewUrl?.startsWith("blob:")) {
        URL.revokeObjectURL(previewUrl);
      }
    };
  }, [previewUrl]);

  function handleFileChange(e: React.ChangeEvent<HTMLInputElement>) {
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

  async function handleRemove() {
    if (!avatarUrl || !onRemove) return;

    try {
      setIsRemoving(true);
      await onRemove();
      setSelectedFile(null);
    } catch (error) {
      console.error("Failed to remove avatar", error);
    } finally {
      setIsRemoving(false);
    }
  }

  return (
    <section className="avatar-upload">
      <div className="avatar-upload__header">
        <p className="avatar-upload__eyebrow">Profile image</p>
        <h3 className="avatar-upload__title">Profile picture</h3>
        <p className="avatar-upload__description">
          Upload a clear photo so your profile feels more personal and trustworthy.
        </p>
      </div>

      <div className="avatar-upload__content">
        <div className="avatar-upload__preview">
          {previewUrl ? (
            <Avatar src={previewUrl} alt="Profile avatar preview" size={120} />
          ) : (
            <div className="avatar-upload__placeholder">👤</div>
          )}
        </div>

        <div className="avatar-upload__controls">
          <label className="avatar-upload__file-label" htmlFor="avatarFile">
            Choose image
          </label>

          <input
            id="avatarFile"
            className="avatar-upload__input"
            type="file"
            accept="image/*"
            onChange={handleFileChange}
          />

          {selectedFile && (
            <div className="avatar-upload__file-info">
              <p className="avatar-upload__file-name">{selectedFile.name}</p>

              <div className="avatar-upload__actions">
                <Button
                  type="button"
                  onClick={handleUpload}
                  disabled={isUploading || isRemoving}
                >
                  {isUploading ? "Uploading..." : "Upload avatar"}
                </Button>

                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => setSelectedFile(null)}
                  disabled={isUploading || isRemoving}
                >
                  Cancel
                </Button>
              </div>
            </div>
          )}

          {!selectedFile && canRemove && (
            <div className="avatar-upload__actions">
              <Button
                type="button"
                variant="secondary"
                onClick={handleRemove}
                disabled={isRemoving || isUploading}
              >
                {isRemoving ? "Removing..." : "Remove avatar"}
              </Button>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
