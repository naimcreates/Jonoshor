import { useI18n } from '../i18n';

interface Props {
  page: number;
  totalPages: number;
  onPage: (page: number) => void;
}

/* Bootstrap pagination list, same markup as the original home.js. */
export default function Pagination({ page, totalPages, onPage }: Props) {
  const { t, num } = useI18n();
  if (totalPages <= 1) return null;

  const pages: number[] = [];
  const start = Math.max(0, Math.min(page - 2, totalPages - 5));
  for (let i = start; i < Math.min(totalPages, start + 5); i += 1) pages.push(i);

  return (
    <nav className="mt-4" aria-label="pagination">
      <ul className="pagination justify-content-center">
        <li className={`page-item${page <= 0 ? ' disabled' : ''}`}>
          <button type="button" className="page-link" disabled={page <= 0} onClick={() => onPage(page - 1)}>
            {t('btn.previous')}
          </button>
        </li>
        {pages.map((p) => (
          <li key={p} className={`page-item${p === page ? ' active' : ''}`}>
            <button type="button" className="page-link" onClick={() => onPage(p)}>
              {num(p + 1)}
            </button>
          </li>
        ))}
        <li className={`page-item${page >= totalPages - 1 ? ' disabled' : ''}`}>
          <button
            type="button"
            className="page-link"
            disabled={page >= totalPages - 1}
            onClick={() => onPage(page + 1)}
          >
            {t('btn.next')}
          </button>
        </li>
      </ul>
    </nav>
  );
}
