import React from 'react';
import { FiArrowUpRight, FiGlobe, FiLayers, FiUsers } from 'react-icons/fi';
import { Link } from 'react-router-dom';

function LandingPage() {
  return (
    <main className="landing-page">
      <nav className="navbar navbar-expand-lg landing-nav">
        <div className="container landing-nav-content">
          <a className="navbar-brand brand-lockup" href="/" aria-label="TalentSync home">
            <span className="brand-mark" aria-hidden="true">
              <FiLayers />
            </span>
            <span>TalentSync</span>
          </a>
          <div className="landing-nav-actions">
            <span className="nav-caption">GLOBAL RECRUITMENT</span>
            <Link className="landing-signin-link" to="/login">
              Sign in
            </Link>
            <Link className="btn landing-start-button" to="/register/candidate">
              Get started
            </Link>
          </div>
        </div>
      </nav>

      <section className="container hero-section">
        <div className="row align-items-center g-5">
          <div className="col-lg-7">
            <p className="eyebrow">
              <span className="eyebrow-dot" />
              A clearer way to connect talent and opportunity
            </p>
            <h1>
              Great teams
              <br />
              start with <span>great people.</span>
            </h1>
            <p className="hero-copy">
              TalentSync Global Recruitment brings your talent acquisition journey
              together, creating a more connected foundation for what comes next.
            </p>
            <a className="btn btn-primary hero-button" href="#about">
              Explore TalentSync <FiArrowUpRight aria-hidden="true" />
            </a>
          </div>
          <div className="col-lg-5">
            <div className="hero-card">
              <div className="card-orbit orbit-one" />
              <div className="card-orbit orbit-two" />
              <div className="card-content">
                <span className="card-icon">
                  <FiUsers aria-hidden="true" />
                </span>
                <p className="card-kicker">PEOPLE FIRST. ALWAYS.</p>
                <h2>Built for better connections.</h2>
                <p className="card-description">
                  A thoughtful starting point for your global recruitment experience.
                </p>
              </div>
              <div className="location-chip">
                <FiGlobe aria-hidden="true" />
                <span>Connecting talent, everywhere</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section className="container intro-section" id="about">
        <div className="intro-rule" />
        <div className="row align-items-start gy-3">
          <div className="col-md-4">
            <p className="section-label">WELCOME TO TALENTSYNC</p>
          </div>
          <div className="col-md-8">
            <p className="intro-copy">
              A modern recruitment platform foundation, designed to support the
              people and possibilities that move organizations forward.
            </p>
          </div>
        </div>
      </section>

      <footer className="container landing-footer">
        <span>TalentSync Global Recruitment</span>
        <span>Connecting people with possibility.</span>
      </footer>
    </main>
  );
}

export default LandingPage;
