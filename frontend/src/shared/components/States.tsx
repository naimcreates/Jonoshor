import { ApiError } from '../api';
import { useI18n } from '../i18n';

/** Turn an unknown thrown value into a message the user can read. */
export function errorMessage(err: unknown, t: (key: string) => string): string {
  if (err instanceof ApiError) {
    if (err.message === 'NETWORK_ERROR') return t('common.networkError');
    return err.message;
  }
  return t('common.error');
}

export function Loading() {
  const { t } = useI18n();
  return (
    <div className="text-center py-5" role="status">
      <div className="spinner-border spinner-border-sm me-2" aria-hidden="true" />
      {t('common.loading')}
    </div>
  );
}

export function ErrorAlert({ error }: { error: unknown }) {
  const { t } = useI18n();
  if (!error) return null;
  const fieldErrors = error instanceof ApiError ? error.fieldErrors : undefined;
  return (
    <div className="alert alert-danger" role="alert">
      <div>{errorMessage(error, t)}</div>
      {fieldErrors && (
        <ul className="mb-0 mt-2">
          {Object.entries(fieldErrors).map(([field, message]) => (
            <li key={field}>{message}</li>
          ))}
        </ul>
      )}
    </div>
  );
}

export function EmptyState({ message }: { message: string }) {
  return <div className="empty-state p-5 text-center">{message}</div>;
}
