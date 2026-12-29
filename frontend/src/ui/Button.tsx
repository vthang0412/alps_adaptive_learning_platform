import React from 'react';

export interface ButtonProps {
  children: React.ReactNode;
  type?: 'submit' | 'button';
  disabled?: boolean;
  variant?: 'primary' | 'secondary';
}

export const Button = ({
  children,
  type = 'submit',
  disabled = false,
  variant = 'primary',
}: ButtonProps) => {
  const variants = {
    primary: 'bg-indigo-600 hover:bg-indigo-700 text-white',
    secondary: 'bg-slate-200 hover:bg-slate-300 text-slate-800',
  };

  return (
    <button
      type={type}
      disabled={disabled}
      className={
        `
        rounded-lg py-2 px-4 text-sm font-medium transition-colors
        ${variants[variant]}
        `
      }
    >
      {children}
    </button>
  );
};
