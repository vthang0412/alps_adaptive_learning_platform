import React from 'react';

export interface InputProps {
  type?: string;
  placeholder?: string;
  value: string;
  onChange: (e: React.ChangeEvent<HTMLInputElement>) => void;
  required?: boolean;
}

export const Input = ({ type = 'text', placeholder, value, onChange, required }: InputProps) => {
  return (
    <input
      type={type}
      placeholder={placeholder}
      value={value}
      onChange={onChange}
      required={required ?? false}
      className="rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm focus:ring-indigo-500 focus:border-indigo-500 block w-full shadow-sm transition-colors"
    />
  );
};
