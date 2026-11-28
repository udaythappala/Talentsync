import React from 'react';

function AuthSubmitButton({ children, loading }) {
  return (
    <button className="btn auth-submit-button" type="submit" disabled={loading}>
      {loading && (
        <span className="spinner-border spinner-border-sm" role="status" aria-hidden="true" />
      )}
      <span>{loading ? 'Please wait...' : children}</span>
    </button>
  );
}

export default AuthSubmitButton;
