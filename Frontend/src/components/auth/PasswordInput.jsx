import React, { useState } from 'react';
import { FiEye, FiEyeOff } from 'react-icons/fi';
import AuthInput from './AuthInput.jsx';

function PasswordInput(props) {
  const [visible, setVisible] = useState(false);

  return (
    <AuthInput
      {...props}
      type={visible ? 'text' : 'password'}
      trailing={
        <button
          className="password-visibility-button"
          type="button"
          onClick={() => setVisible((current) => !current)}
          aria-label={visible ? 'Hide password' : 'Show password'}
          aria-pressed={visible}
        >
          {visible ? <FiEyeOff aria-hidden="true" /> : <FiEye aria-hidden="true" />}
        </button>
      }
    />
  );
}

export default PasswordInput;
