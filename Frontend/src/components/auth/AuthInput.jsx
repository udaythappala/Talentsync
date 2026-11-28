import React from 'react';

function AuthInput({
  id,
  label,
  type = 'text',
  value,
  onChange,
  error,
  placeholder,
  autoComplete,
  trailing,
  hint,
}) {
  return (
    <div className="auth-field">
      <label className="form-label" htmlFor={id}>
        {label}
      </label>
      <div className={`auth-input-wrap${error ? ' has-error' : ''}`}>
        <input
          className="form-control auth-input"
          id={id}
          name={id}
          type={type}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          autoComplete={autoComplete}
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : hint ? `${id}-hint` : undefined}
        />
        {trailing}
      </div>
      {error && (
        <p className="auth-field-error" id={`${id}-error`}>
          {error}
        </p>
      )}
      {!error && hint && (
        <p className="auth-field-hint" id={`${id}-hint`}>
          {hint}
        </p>
      )}
    </div>
  );
}

export default AuthInput;
