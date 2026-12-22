const navigation = ["Dashboard", "Requests", "Purchase orders", "Inventory", "Vendors", "Products"];

export default function App() {
  return (
    <div className="app-shell">
      <header className="topbar">
        <a className="brand" href="#dashboard" aria-label="ProcureFlow dashboard">
          <span className="brand-mark" aria-hidden="true">P</span>
          <span>ProcureFlow</span>
        </a>
        <nav className="main-nav" aria-label="Main navigation">
          {navigation.map((item, index) => (
            <a key={item} href={`#${item.toLowerCase().replaceAll(" ", "-")}`} aria-current={index === 0 ? "page" : undefined} className={index === 0 ? "nav-link active" : "nav-link"}>
              {item}
            </a>
          ))}
        </nav>
        <div className="profile-chip"><span className="avatar">RY</span><span className="profile-copy"><strong>Workspace</strong><small>Administrator</small></span></div>
      </header>
      <main className="page-content">
        <div className="page-heading"><div><p className="eyebrow">PURCHASING WORKSPACE</p><h1>Good morning</h1><p className="muted">Your operations overview will appear here as each project phase is built.</p></div><span className="phase-pill"><span className="pulse" /> Phase 1 · Foundation</span></div>
        <section className="starter-grid" aria-label="Project areas">
          <article className="starter-card"><span className="card-icon blue">01</span><div><h2>Purchase requests</h2><p>Requests will move through a clear approval workflow.</p></div><span className="coming">Coming in Phase 3</span></article>
          <article className="starter-card"><span className="card-icon teal">02</span><div><h2>Purchase orders</h2><p>Approved demand will become supplier orders.</p></div><span className="coming">Coming in Phase 4</span></article>
          <article className="starter-card"><span className="card-icon amber">03</span><div><h2>Inventory</h2><p>Every stock change will have a traceable movement.</p></div><span className="coming">Coming in Phase 4</span></article>
        </section>
        <section className="foundation-panel"><div className="panel-copy"><span className="status-dot" /><div><h2>Project foundation</h2><p>Product scope, workflow rules, data design, and API boundaries are being established before feature work.</p></div></div><span className="panel-label">IN PROGRESS</span></section>
        <footer>ProcureFlow <span>Internal purchasing and inventory workspace</span></footer>
      </main>
    </div>
  );
}
