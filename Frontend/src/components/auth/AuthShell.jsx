import React from 'react';
import { FiLayers } from 'react-icons/fi';
import { Link } from 'react-router-dom';

function AuthShell({ children, eyebrow, heading, description }) {
  return (
    <main className="auth-page">
      <section className="auth-story-panel">
        <Link className="brand-lockup auth-brand" to="/" aria-label="TalentSync home">
          <span className="brand-mark" aria-hidden="true">
            <FiLayers />
          </span>
          <span>TalentSync</span>
        </Link>
        <div className="auth-story-copy">
          <p className="auth-story-eyebrow">GLOBAL RECRUITMENT</p>
          <h1>Make room for what talent can do.</h1>
          <p>
            A connected experience for the people building teams and the people
            ready to shape what comes next.
          </p>
        </div>
        <p className="auth-story-footer">TalentSync Global Recruitment</p>
      </section>

      <section className="auth-form-panel">
        <div className="auth-form-wrap">
          <Link className="brand-lockup auth-mobile-brand" to="/" aria-label="TalentSync home">
            <span className="brand-mark" aria-hidden="true">
              <FiLayers />
            </span>
            <span>TalentSync</span>
          </Link>
          <p className="auth-form-eyebrow">{eyebrow}</p>
          <h2>{heading}</h2>
          <p className="auth-form-description">{description}</p>
          {children}
          <p className="auth-privacy-note">
            Your account information is used only to support your TalentSync experience.
          </p>
        </div>
      </section>
    </main>
  );
}

export default AuthShell;
