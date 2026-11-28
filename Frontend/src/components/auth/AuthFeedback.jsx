import React from 'react';

function AuthFeedback({ type = 'error', children }) {
  if (!children) {
    return null;
  }

  return (
    <div
      className={`auth-feedback auth-feedback-${type}`}
      role={type === 'error' ? 'alert' : 'status'}
      aria-live={type === 'error' ? 'assertive' : 'polite'}
    >
      {children}
    </div>
  );
}

export default AuthFeedback;
