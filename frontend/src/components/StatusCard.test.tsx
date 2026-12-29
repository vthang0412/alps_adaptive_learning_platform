import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { StatusCard } from './StatusCard';

describe('StatusCard', () => {
  it('hiển thị tên dịch vụ và trạng thái UP', () => {
    render(
      <StatusCard name="Backend" status="UP" detail="alps-backend – UP" />
    );
    const card = screen.getByTestId('status-card');
    expect(card).toBeInTheDocument();
    expect(card).toHaveTextContent('Backend');
    expect(card).toHaveTextContent('UP');
    expect(card).toHaveTextContent('alps-backend');
  });

  it('hiển thị trạng thái DOWN', () => {
    render(
      <StatusCard name="AI Service" status="DOWN" detail="Không thể kết nối tới dịch vụ" />
    );
    const card = screen.getByTestId('status-card');
    expect(card).toBeInTheDocument();
    expect(card).toHaveTextContent('AI Service');
    expect(card).toHaveTextContent('DOWN');
    expect(card).toHaveTextContent('Không thể kết nối');
  });
});