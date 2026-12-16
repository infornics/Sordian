import { Header } from "@/components/layout/header/Header";
import { SiteEffects } from "@/components/theme";

export default function Home() {
  return (
    <>
      <Header />

      <main id="top">
        <canvas id="field" aria-hidden="true"></canvas>
        <div className="w hero">
          <div className="intro">
            <h1 className="rise">
              Your rules, checked before{" "}
              <span className="mark">
                GitHub
                <svg
                  viewBox="0 0 100 10"
                  preserveAspectRatio="none"
                  aria-hidden="true"
                >
                  <path pathLength="1" d="M1 7C30 2 70 2 99 6" />
                </svg>
              </span>{" "}
              changes
            </h1>
            <div className="rise b">
              <p>
                Sordian is a gateway for private GitHub organization
                repositories. It checks pushes and pull request merges against
                your policy, and GitHub stays the canonical home of your code
              </p>
            </div>
          </div>
          <div className="persp rise c">
            <div className="stage" id="stage">
              <div className="chrome">
                <i></i>
                <i></i>
                <i></i>
                <span>example repository</span>
              </div>
              <div className="tries" role="group" aria-label="Try an action">
                <button className="btn" data-i="0" aria-pressed="true">
                  Push a feature branch
                </button>
                <button className="btn" data-i="1" aria-pressed="false">
                  Push to main
                </button>
                <button className="btn" data-i="2" aria-pressed="false">
                  Force push
                </button>
                <button className="btn" data-i="3" aria-pressed="false">
                  Delete a branch
                </button>
                <button className="btn" data-i="4" aria-pressed="false">
                  Merge without approval
                </button>
              </div>
              <div className="graph">
                <svg
                  className="g"
                  viewBox="0 0 1040 250"
                  role="img"
                  aria-label="Commit graph: a change travels from a developer toward GitHub and is checked at the Sordian gate"
                >
                  <text x="320" y="32">
                    developer
                  </text>
                  <text x="660" y="32" textAnchor="middle">
                    gate
                  </text>
                  <text x="880" y="32" textAnchor="end">
                    GitHub
                  </text>
                  <path className="rail main" d="M40 90H1000" />
                  <path
                    className="rail feat"
                    d="M150 90C210 90 210 180 280 180H1000"
                  />
                  <path className="flow" d="M40 90H1000" />
                  <path
                    className="flow"
                    d="M150 90C210 90 210 180 280 180H1000"
                  />
                  <text x="320" y="68">
                    main
                  </text>
                  <text x="320" y="218" id="ref">
                    feature/refunds
                  </text>
                  <circle className="node m" cx="70" cy="90" r="7" />
                  <circle className="node m" cx="150" cy="90" r="7" />
                  <circle className="node m" cx="860" cy="90" r="7" />
                  <circle className="node" cx="340" cy="180" r="7" />
                  <circle className="node" cx="860" cy="180" r="7" />
                  <defs>
                    <linearGradient id="au" x1="0" y1="0" x2="1" y2="0">
                      <stop stopColor="#a86a00" />
                      <stop offset=".45" stopColor="#fde68a" />
                      <stop offset="1" stopColor="#c88a00" />
                    </linearGradient>
                  </defs>
                  <rect
                    x="654"
                    y="46"
                    width="12"
                    height="188"
                    rx="6"
                    fill="url(#au)"
                    opacity=".3"
                  />
                  <g id="gm" transform="translate(660 180)">
                    <rect
                      id="slab"
                      x="-9"
                      y="-34"
                      width="18"
                      height="68"
                      rx="9"
                      fill="url(#au)"
                    />
                    <circle id="ring" r="14" />
                  </g>
                  <g id="dot">
                    <circle
                      r="12"
                      fill="#0d0c0a"
                      stroke="#fff"
                      strokeWidth="3"
                    />
                    <circle r="4" id="core" fill="#fff" />
                  </g>
                </svg>
              </div>
              <div className="out" aria-live="polite">
                <div className="verdict" id="v">
                  Accepted
                </div>
                <div>
                  <code id="cmd">git push origin feature/refunds</code>
                  <p id="why">
                    A fast-forward update to an unprotected branch is forwarded.
                    Success is reported after GitHub confirms it
                  </p>
                </div>
              </div>
            </div>
          </div>
          <p className="note">
            Interactive illustration with example branch names. It runs in your
            browser and sends nothing
          </p>
        </div>

        <section id="rules" className="w">
          <div>
            <h2>What Sordian stops</h2>
            <p>
              Rules apply to writes that go through the gateway, so regular
              developers should have no direct write access to governed
              repositories
            </p>
          </div>
          <div className="rows">
            <div>
              <div className="art" aria-hidden="true">
                <svg
                  viewBox="0 0 320 152"
                  preserveAspectRatio="xMidYMid meet"
                  fill="none"
                  strokeWidth="3"
                  strokeLinecap="round"
                >
                  <path d="M24 76H296" stroke="#3b82f6" />
                  <circle
                    cx="56"
                    cy="76"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <circle
                    cx="250"
                    cy="76"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <rect
                    x="154"
                    y="34"
                    width="16"
                    height="84"
                    rx="8"
                    fill="#f0b100"
                  />
                  <path
                    className="draw"
                    d="M60 126C100 126 100 76 132 76"
                    stroke="#8b5cf6"
                  />
                  <path d="M125 69l14 14m0-14l-14 14" stroke="#f87171" />
                  <text x="24" y="42">
                    main
                  </text>
                </svg>
              </div>
              <div>
                <h3>Pushes to protected branches</h3>
                <code>main, release/*</code>
              </div>
              <p>
                Match exact names or glob patterns. Developer pushes to them are
                rejected
              </p>
            </div>
            <div>
              <div className="art" aria-hidden="true">
                <svg
                  viewBox="0 0 320 152"
                  preserveAspectRatio="xMidYMid meet"
                  fill="none"
                  strokeWidth="3"
                  strokeLinecap="round"
                >
                  <path d="M24 100H296" stroke="#3b82f6" />
                  <circle
                    cx="56"
                    cy="100"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <circle
                    cx="120"
                    cy="100"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <circle
                    cx="184"
                    cy="100"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <circle
                    cx="248"
                    cy="100"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <path
                    className="draw"
                    d="M120 100C140 44 160 44 190 44H260"
                    stroke="#f87171"
                  />
                  <circle
                    cx="190"
                    cy="44"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#f87171"
                  />
                  <circle
                    cx="250"
                    cy="44"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#f87171"
                  />
                  <path d="M143 51l14 14m0-14l-14 14" stroke="#f87171" />
                  <text x="24" y="132">
                    history stays
                  </text>
                </svg>
              </div>
              <div>
                <h3>History rewrites</h3>
                <code>non-fast-forward</code>
              </div>
              <p>
                Updates that are not fast-forwards are rejected on every branch,
                with or without <span className="mono">--force</span>
              </p>
            </div>
            <div>
              <div className="art" aria-hidden="true">
                <svg
                  viewBox="0 0 320 152"
                  preserveAspectRatio="xMidYMid meet"
                  fill="none"
                  strokeWidth="3"
                  strokeLinecap="round"
                >
                  <path d="M24 52H296" stroke="#3b82f6" />
                  <path
                    className="draw"
                    d="M70 52C100 52 100 104 130 104H270"
                    stroke="#8b5cf6"
                  />
                  <circle
                    cx="70"
                    cy="52"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#3b82f6"
                  />
                  <circle
                    cx="150"
                    cy="104"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#8b5cf6"
                  />
                  <circle
                    cx="210"
                    cy="104"
                    r="7"
                    fill="#0d0c0a"
                    stroke="#8b5cf6"
                  />
                  <path d="M263 97l14 14m0-14l-14 14" stroke="#f87171" />
                  <text x="24" y="136">
                    release/2.4
                  </text>
                </svg>
              </div>
              <div>
                <h3>Branch deletion</h3>
                <code>denied by default</code>
              </div>
              <p>
                Deleting and recreating a branch cannot be used to reset its
                history
              </p>
            </div>
            <div>
              <div className="art" aria-hidden="true">
                <svg
                  viewBox="0 0 320 152"
                  preserveAspectRatio="xMidYMid meet"
                  fill="none"
                  strokeWidth="3"
                  strokeLinecap="round"
                >
                  <g stroke="#4ade80">
                    <circle cx="90" cy="64" r="22" />
                    <path d="M81 64l7 7 12-14" />
                  </g>
                  <circle
                    className="draw"
                    cx="160"
                    cy="64"
                    r="22"
                    stroke="#a8a29e"
                  />
                  <path d="M214 64h28" stroke="#57534e" />
                  <rect
                    x="250"
                    y="46"
                    width="16"
                    height="36"
                    rx="8"
                    fill="#f0b100"
                  />
                  <text x="68" y="124">
                    approval missing
                  </text>
                </svg>
              </div>
              <div>
                <h3>Unapproved merges</h3>
                <code>Pro and above</code>
              </div>
              <p>
                The service merges only with enough eligible approvals for the
                current revision. Authors cannot approve their own pull request
                by default
              </p>
            </div>
            <div>
              <div className="art" aria-hidden="true">
                <svg
                  viewBox="0 0 320 152"
                  preserveAspectRatio="xMidYMid meet"
                  fill="none"
                  strokeWidth="3"
                  strokeLinecap="round"
                >
                  <path
                    d="M24 76H92l14-30 20 62 18-46 12 14H296"
                    stroke="#f0b100"
                  />
                  <circle cx="106" cy="46" r="7" fill="#f87171" />
                  <text x="24" y="132">
                    permission drift
                  </text>
                </svg>
              </div>
              <div>
                <h3>Silent permission changes</h3>
                <code>Pro and above</code>
              </div>
              <p>
                Scheduled checks look for GitHub permission drift. An audit log
                records decisions, with secrets scrubbed
              </p>
            </div>
          </div>
        </section>

        <section id="how" className="w">
          <h2>How a change reaches GitHub</h2>
          <div className="flows">
            <div>
              <h3>A push</h3>
              <ol>
                <li>
                  <b>Receive</b>
                  <p>Git objects arrive in isolated temporary storage</p>
                </li>
                <li className="gate">
                  <b>Check</b>
                  <p>Identity, target refs, history and policy are evaluated</p>
                </li>
                <li>
                  <b>Forward</b>
                  <p>
                    The latest branch state is rechecked and the permitted
                    update is sent on
                  </p>
                </li>
                <li>
                  <b>Confirm</b>
                  <p>
                    You see success only after GitHub confirms. An uncertain
                    result is reconciled first
                  </p>
                </li>
              </ol>
            </div>
            <div>
              <h3>A pull request merge</h3>
              <ol>
                <li>
                  <b>Open</b>
                  <p>Push a feature branch and open a pull request on GitHub</p>
                </li>
                <li className="gate">
                  <b>Evaluate</b>
                  <p>
                    Reviews are read from GitHub and compared with your approval
                    rule
                  </p>
                </li>
                <li>
                  <b>Recheck</b>
                  <p>
                    The head commit and conditions are verified again just
                    before merging
                  </p>
                </li>
                <li>
                  <b>Merge</b>
                  <p>The governance service merges and records the decision</p>
                </li>
              </ol>
            </div>
          </div>
        </section>

        <section className="w split">
          <div>
            <h2>Keep using git push</h2>
            <p>
              Fetch from GitHub as before. Point pushes at the push URL for your
              repository in Sordian
            </p>
          </div>
          <div className="term">
            <div className="chrome">
              <i></i>
              <i></i>
              <i></i>
              <span>terminal</span>
              <button className="btn" id="copy">
                Copy commands
              </button>
            </div>
            <pre>
              <span>{"# set the push URL only; fetch stays on GitHub"}</span>
              {`
git remote set-url --push origin "$SORDIAN_PUSH_URL"

`}
              <span>{"# check both URLs"}</span>
              {`
git remote -v

git push origin feature/my-change`}
            </pre>
          </div>
        </section>

        <section id="pricing" className="w">
          <h2>Pricing</h2>
          <div className="plans">
            <article className="plan">
              <div>
                <h3>Free</h3>
                <div className="price">$0</div>
                <p>Up to 3 enrolled repositories</p>
              </div>
              <ul>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>Protected branch glob rules</span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>Branch deletion bans</span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>Force-push blocking</span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>GitHub and Google sign-in</span>
                </li>
              </ul>
              <a className="btn" href="https://sordian.infornics.com/login">
                Start free
              </a>
            </article>
            <article className="plan pro">
              <div>
                <h3>Pro (Team)</h3>
                <div className="price tba">Price to be announced</div>
                <p>Unlimited enrolled repositories</p>
              </div>
              <ul>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>
                    Pull request merge governance, rechecked just before merging
                  </span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>Scheduled GitHub permission drift detection</span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>Audit event log with secrets scrubbed</span>
                </li>
              </ul>
              <a className="btn pri" href="https://sordian.infornics.com/login">
                Sign in
              </a>
            </article>
            <article className="plan self">
              <div>
                <h3>Self-hosted</h3>
                <div className="price">$0</div>
                <p>
                  Bring your own infrastructure. Hosting and database costs are
                  yours
                </p>
              </div>
              <ul>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>
                    Deploy on Render, Netlify, EC2 or any VPS with Docker or
                    Docker Compose
                  </span>
                </li>
                <li>
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="1.5"
                    aria-hidden="true"
                  >
                    <path d="M5 12.5l4.5 4.5L19 7.5" />
                  </svg>
                  <span>
                    Use your own PostgreSQL or Supabase database, with Flyway
                    migrations
                  </span>
                </li>
              </ul>
            </article>
          </div>
        </section>

        <section id="faq" className="w split">
          <div>
            <h2>Questions</h2>
          </div>
          <div>
            <details>
              <summary>Does Sordian replace GitHub?</summary>
              <p>
                No. GitHub keeps your branches, commits and pull requests, and
                reviews happen there
              </p>
            </details>
            <details>
              <summary>Why not use GitHub branch protection?</summary>
              <p>
                You can if your plan covers it.{" "}
                <a href="https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches">
                  GitHub's documentation
                </a>{" "}
                (checked 5 December 2026) says GitHub Free for organizations
                supports protected branches only in public repositories. Sordian
                does not replicate every GitHub protection feature
              </p>
            </details>
            <details>
              <summary>Can an organization owner bypass it?</summary>
              <p>
                Yes, potentially. An owner can remove the app, change
                permissions or grant direct access. Sordian is not tamper-proof
                against owners
              </p>
            </details>
            <details>
              <summary>Is every --force push blocked?</summary>
              <p>
                Every non-fast-forward update is. A fast-forward push sent with
                --force rewrites no history and cannot be told apart from a
                normal one
              </p>
            </details>
            <details>
              <summary>What if the gateway is unavailable?</summary>
              <p>
                The push fails and you can retry later. It is not rerouted
                straight to GitHub
              </p>
            </details>
            <details>
              <summary>Is my code stored?</summary>
              <p>
                Git objects needed to check a push are held temporarily on the
                gateway. Sordian is not a permanent mirror of your repository
              </p>
            </details>
          </div>
        </section>

        <div className="w end">
          <svg
            viewBox="0 0 500 260"
            preserveAspectRatio="xMaxYMid slice"
            fill="none"
            stroke="#241600"
            strokeWidth="6"
            aria-hidden="true"
          >
            <path d="M0 80H500M60 80C130 80 130 190 200 190H500M240 190C300 190 300 130 360 130H500" />
            <g fill="#f0b100">
              <circle cx="60" cy="80" r="13" />
              <circle cx="240" cy="190" r="13" />
              <circle cx="420" cy="130" r="13" />
            </g>
            <rect
              x="320"
              y="20"
              width="22"
              height="220"
              rx="11"
              fill="#241600"
            />
          </svg>
          <h2>Put a gate in front of main</h2>
          <a className="btn pri" href="https://sordian.infornics.com/login">
            Sign up or sign in
          </a>
        </div>
      </main>
      <footer>
        <div className="w">
          <div className="src">
            <a href="https://git-scm.com/docs/git-push">
              Git push documentation
            </a>
            <a href="https://docs.github.com/en/organizations/managing-user-access-to-your-organizations-repositories/managing-repository-roles/repository-roles-for-an-organization">
              GitHub repository roles
            </a>
          </div>
          <p>
            © 2026 Infornics. GitHub is a trademark of GitHub, Inc. Sordian is
            not affiliated with or endorsed by GitHub
          </p>
        </div>
      </footer>
      <SiteEffects />
    </>
  );
}
