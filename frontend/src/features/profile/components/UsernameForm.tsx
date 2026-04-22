import { useEffect, useState } from "react";
import type { UpdateUserRequest } from "../../../shared/types/user";
import Button from "../../../shared/ui/Button";
import Input from "../../../shared/ui/Input";
import "./UsernameForm.css";

type Props = {
  name: string;
  email?: string | null;
  onSave: (data: UpdateUserRequest) => Promise<void>;
};

export default function UsernameForm({ name, email, onSave }: Props) {
  const [username, setUsername] = useState(name);
  const [isSaving, setIsSaving] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const trimmedInitialName = name.trim();
  const trimmedUsername = username.trim();
  const hasChanges = trimmedUsername !== trimmedInitialName;
  const isEmpty = trimmedUsername.length === 0;

  useEffect(() => {
    setUsername(name);
  }, [name]);

  async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setMessage(null);

    const trimmedName = username.trim();
    if (!trimmedName) {
      setMessage("Name cannot be empty.");
      return;
    }

    if (trimmedName === trimmedInitialName) {
      setMessage("You have not changed your name yet.");
      return;
    }

    try {
      setIsSaving(true);
      await onSave({ name: trimmedName });
      setMessage("Name updated successfully.");
    } catch (error) {
      console.error(error);
      setMessage("Failed to update name.");
    } finally {
      setIsSaving(false);
    }
  }

  return (
    <form className="username-form" onSubmit={handleSubmit}>
      <div className="username-form__header">
        <p className="username-form__eyebrow">Account details</p>
        <h2 className="username-form__title">Account info</h2>
        <p className="username-form__description">
          This is the name other users see across your profile, recommendations
          and connections.
        </p>
      </div>

      <div className="username-form__field">
        {email && (
          <div className="username-form__field-meta username-form__field-meta--stacked">
            <p className="username-form__static-label">Email address</p>
            <p className="username-form__static-value">{email}</p>
          </div>
        )}
        <Input
          id="name"
          name="name"
          label="Display name"
          placeholder="Enter your name"
          value={username}
          onChange={(e) => {
            setUsername(e.target.value);
            if (message) {
              setMessage(null);
            }
          }}
          maxLength={100}
        />
        <div className="username-form__field-meta">
          <p className="username-form__count">{trimmedUsername.length}/100</p>
        </div>
      </div>

      <div className="username-form__actions">
        <Button type="submit" disabled={isSaving || isEmpty || !hasChanges}>
          {isSaving ? "Saving..." : "Save name"}
        </Button>
      </div>

      {message && (
        <p
          className={`username-form__message ${
            message.toLowerCase().includes("failed") ||
            message.toLowerCase().includes("cannot") ||
            message.toLowerCase().includes("have not changed")
              ? "username-form__message--error"
              : "username-form__message--success"
          }`}
        >
          {message}
        </p>
      )}
    </form>
  );
}
