type AvatarUploadProps = {
  avatarUrl?: string;
};

export default function AvatarUpload({ avatarUrl }: AvatarUploadProps) {
  return (
    <div>
      <h3>Profile Picture</h3>

      <img
        src={avatarUrl || "https://placehold.co/120x120"}
        alt="avatar"
        width={120}
        height={120}
      />

      <div>
        <input type="file" />
      </div>
    </div>
  );
}