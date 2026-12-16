export function Header() {
  return (
    <header id="hd">
      <div className="w bar">
        <a className="logo" href="#top">
          <svg width="24" height="24" viewBox="0 0 24 24" aria-hidden="true">
            <rect width="24" height="24" rx="6" fill="var(--accent)" />
            <path
              d="M4 12h16M12 6v12"
              stroke="var(--on-accent)"
              strokeWidth="2.5"
              strokeLinecap="round"
            />
          </svg>
          Sordian
        </a>
        <nav id="nav" aria-label="Main">
          <a href="#rules">Rules</a>
          <a href="#how">How it works</a>
          <a href="#pricing">Pricing</a>
          <a href="#faq">FAQ</a>
        </nav>
        <div className="acts">
          <button
            className="btn icon"
            id="theme"
            aria-label="Switch color theme"
          >
            <svg
              width="18"
              height="18"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.5"
              aria-hidden="true"
            >
              <circle cx="12" cy="12" r="8" />
              <path d="M12 4a8 8 0 0 1 0 16z" fill="currentColor" />
            </svg>
          </button>
          <a
            className="btn pri signin"
            href="/login"
          >
            Sign in
          </a>
          <button
            className="btn icon"
            id="menu"
            aria-label="Menu"
            aria-expanded="false"
            aria-controls="nav"
          >
            <svg
              width="18"
              height="18"
              viewBox="0 0 24 24"
              stroke="currentColor"
              strokeWidth="1.5"
              aria-hidden="true"
            >
              <path d="M4 7h16M4 12h16M4 17h16" />
            </svg>
          </button>
        </div>
      </div>
    </header>
  );
}
