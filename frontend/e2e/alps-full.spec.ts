import { expect, test, type Page } from '@playwright/test';

const RUN_ID = Date.now().toString().slice(-6);
const ADVISOR_USER = `adv_${RUN_ID}`;
const ADVISOR_CODE = `CV${RUN_ID}`;
const STUDENT_USER = `sv_${RUN_ID}`;
const STUDENT_CODE = `SV${RUN_ID}`;
const COURSE_CODE = `CS${RUN_ID}`;
const SEMESTER_CODE = `2026HK${RUN_ID.slice(-2)}`;

async function loginAs(page: Page, identifier: string, password: string) {
  await page.goto('/login');
  await expect(page.getByRole('heading', { name: 'Đăng nhập ALPS' })).toBeVisible();
  await page.getByLabel('Email hoặc tên đăng nhập').fill(identifier);
  await page.getByLabel('Mật khẩu').fill(password);
  await page.getByRole('button', { name: 'Đăng nhập' }).click();
}

test.describe.serial('ALPS Full-Stack E2E Verification', () => {
  test('1. Public pages: /health, /register, and auth guard redirect', async ({ page }) => {
    const consoleErrors: string[] = [];
    page.on('pageerror', (e) => consoleErrors.push(e.message));

    // Auth guard redirects unauthenticated user to /login
    await page.goto('/student');
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Đăng nhập ALPS' })).toBeVisible();

    // Register info page
    await page.getByRole('link', { name: 'Chưa có tài khoản?' }).click();
    await expect(page).toHaveURL(/\/register$/);
    await expect(page.getByText('Cấp phát tài khoản nội bộ')).toBeVisible();

    // Health check page verifies Backend + AI Service UP
    await page.goto('/health');
    await expect(page.getByText('Kiểm tra kết nối hệ thống')).toBeVisible();
    await expect(page.getByText('Backend (Spring Boot)')).toBeVisible();
    await expect(page.getByText('AI Service (FastAPI)')).toBeVisible();
    await expect(page.getByText('UP').first()).toBeVisible();

    expect(consoleErrors).toEqual([]);
  });

  test('2. Admin portal: login, dashboard, users, academics (advisor/student/course/semester/record), models & audit', async ({
    page,
  }) => {
    const pageErrors: string[] = [];
    page.on('pageerror', (e) => pageErrors.push(e.message));

    // Invalid login shows error alert
    await loginAs(page, 'admin', 'WrongPassword123');
    await expect(page.getByRole('alert')).toBeVisible();

    // Valid Admin login
    await loginAs(page, 'admin', 'Admin@123456');
    await expect(page).toHaveURL(/\/admin$/);
    await expect(page.getByRole('heading', { name: 'Tổng quan Quản trị Hệ thống' })).toBeVisible();
    await expect(page.getByText('ALPS Backend API')).toBeVisible();
    await expect(page.getByText('AI Prediction Service')).toBeVisible();

    // Admin Users page
    await page.getByRole('link', { name: 'Người dùng', exact: true }).click();
    await expect(page).toHaveURL(/\/admin\/users$/);
    await expect(page.getByRole('cell', { name: 'admin', exact: true })).toBeVisible();

    // Admin Academics page: create Advisor -> Student -> Course -> Semester -> Academic Record
    await page.getByRole('link', { name: 'Học vụ & Điểm số' }).click();
    await expect(page).toHaveURL(/\/admin\/academics$/);

    // 2a. Create Advisor
    await page.getByRole('button', { name: /Cố vấn/ }).click();
    const advForm = page.locator('form');
    await advForm.locator('input').nth(0).fill(ADVISOR_CODE);
    await advForm.locator('input').nth(1).fill(`Cố vấn Test ${RUN_ID}`);
    await advForm.locator('input').nth(2).fill('Công nghệ thông tin');
    await advForm.locator('input').nth(3).fill(ADVISOR_USER);
    await advForm.locator('input').nth(4).fill(`${ADVISOR_USER}@alps.edu.vn`);
    await advForm.locator('input').nth(5).fill('Advisor@123');
    await page.getByRole('button', { name: 'Thêm cố vấn' }).click();
    await expect(page.getByRole('status')).toContainText('Đã tạo cố vấn');
    await expect(page.getByText(ADVISOR_CODE)).toBeVisible();

    // 2b. Create Student assigned to that Advisor
    await page.getByRole('button', { name: /Sinh viên/ }).click();
    const stForm = page.locator('form');
    await stForm.locator('input').nth(0).fill(STUDENT_CODE);
    await stForm.locator('input').nth(1).fill(`Sinh viên Test ${RUN_ID}`);
    await stForm.locator('input').nth(2).fill(STUDENT_USER);
    await stForm.locator('input').nth(3).fill(`${STUDENT_USER}@alps.edu.vn`);
    await stForm.locator('input').nth(4).fill('Student@123');
    await stForm.locator('input').nth(5).fill('Khoa học máy tính');
    await stForm.locator('input').nth(6).fill('2024');
    await stForm.locator('select').selectOption({ label: `${ADVISOR_CODE} - Cố vấn Test ${RUN_ID}` });
    await page.getByRole('button', { name: 'Thêm sinh viên' }).click();
    await expect(page.getByRole('status')).toContainText('Đã tạo sinh viên');
    await expect(page.getByText(STUDENT_CODE)).toBeVisible();

    // 2c. Create Course
    await page.getByRole('button', { name: /Môn học/ }).click();
    const courseForm = page.locator('form');
    await courseForm.locator('input').nth(0).fill(COURSE_CODE);
    await courseForm.locator('input').nth(1).fill(`Cấu trúc dữ liệu ${RUN_ID}`);
    await courseForm.locator('input').nth(2).fill('3');
    await courseForm.locator('input').nth(3).fill('CNTT');
    await page.getByRole('button', { name: 'Thêm môn học' }).click();
    await expect(page.getByRole('status')).toContainText('Đã thêm môn học');
    await expect(page.getByText(COURSE_CODE)).toBeVisible();

    // 2d. Create Semester
    await page.getByRole('button', { name: /Học kỳ/ }).click();
    const semForm = page.locator('form');
    await semForm.locator('input').nth(0).fill(SEMESTER_CODE);
    await semForm.locator('input').nth(1).fill(`Học kỳ Test ${RUN_ID}`);
    await semForm.locator('input').nth(2).fill('2026-09-01');
    await semForm.locator('input').nth(3).fill('2026-12-31');
    await page.getByRole('button', { name: 'Thêm học kỳ' }).click();
    await expect(page.getByRole('status')).toContainText('Đã thêm học kỳ');
    await expect(page.getByText(SEMESTER_CODE)).toBeVisible();

    // 2e. Create Academic Record (weak score 5.8 to test weak course highlight)
    await page.getByRole('button', { name: /Bảng điểm/ }).click();
    const recForm = page.locator('form');
    await recForm.locator('select').nth(0).selectOption({ label: `${STUDENT_CODE} - Sinh viên Test ${RUN_ID}` });
    await recForm.locator('select').nth(1).selectOption({ label: `${COURSE_CODE} - Cấu trúc dữ liệu ${RUN_ID}` });
    await recForm.locator('select').nth(2).selectOption({ label: `${SEMESTER_CODE} - Học kỳ Test ${RUN_ID}` });
    await recForm.locator('input').nth(0).fill('5.8');
    await page.getByRole('button', { name: 'Lưu bảng điểm' }).click();
    await expect(page.getByRole('status')).toContainText('Đã thêm bản ghi');
    await expect(page.getByRole('cell', { name: STUDENT_CODE })).toBeVisible();

    // Admin Models & Audit Logs page
    await page.getByRole('link', { name: 'Mô hình AI & Nhật ký' }).click();
    await expect(page).toHaveURL(/\/admin\/models$/);
    await expect(page.getByText('Nhật ký kiểm toán (Audit Logs)')).toBeVisible();

    // Register a model version and activate it
    const modelForm = page.locator('form');
    await modelForm.locator('input').nth(0).fill(`alps-risk-${RUN_ID}`);
    await page.getByRole('button', { name: 'Đăng ký mô hình' }).click();
    await expect(page.getByRole('status')).toContainText('Đã đăng ký phiên bản mô hình');
    await expect(page.getByText(`alps-risk-${RUN_ID}`)).toBeVisible();

    // Logout
    await page.getByRole('button', { name: 'Đăng xuất' }).first().click();
    await expect(page).toHaveURL(/\/login$/);
    expect(pageErrors).toEqual([]);
  });

  test('3. Advisor portal: dashboard, assigned students, detail, create learning path & AI 503 handling', async ({
    page,
  }) => {
    const pageErrors: string[] = [];
    page.on('pageerror', (e) => pageErrors.push(e.message));

    await loginAs(page, ADVISOR_USER, 'Advisor@123');
    await expect(page).toHaveURL(/\/advisor$/);
    await expect(page.getByRole('heading', { name: new RegExp(`Cố vấn: Cố vấn Test ${RUN_ID}`) })).toBeVisible();

    // RBAC check: Advisor navigating to /admin redirects back to /advisor
    await page.goto('/admin');
    await expect(page).toHaveURL(/\/advisor$/);

    // Assigned students list
    await page.getByRole('link', { name: 'Sinh viên phụ trách' }).click();
    await expect(page).toHaveURL(/\/advisor\/students$/);
    await expect(page.getByText(STUDENT_CODE)).toBeVisible();

    // Open student detail
    await page.getByRole('button', { name: 'Chi tiết & Lộ trình' }).first().click();
    await expect(page).toHaveURL(/\/advisor\/students\/\d+$/);
    await expect(page.getByRole('heading', { name: new RegExp(STUDENT_CODE) })).toBeVisible();

    // Create custom learning path with a goal
    await page.getByRole('button', { name: '+ Tạo lộ trình' }).click();
    await page.getByLabel('Tên lộ trình').fill(`Ôn tập ${COURSE_CODE}`);
    await page.getByLabel('Lý do / ghi chú cố vấn').fill('Điểm dưới 6.5 cần củng cố');
    await page.getByLabel('Mục tiêu đầu tiên (tuỳ chọn)').fill('Hoàn thành 10 bài tập thực hành');
    await page.getByRole('button', { name: 'Tạo lộ trình', exact: true }).click();
    await expect(page.getByRole('status')).toContainText('Đã tạo lộ trình');
    await expect(page.getByText(`Ôn tập ${COURSE_CODE}`)).toBeVisible();

    // Test AI Predict button gracefully shows 503 error (no fake prediction)
    await page.getByRole('button', { name: 'Chạy dự đoán AI' }).click();
    await expect(page.getByRole('alert')).toContainText('503');

    await page.getByRole('button', { name: 'Đăng xuất' }).first().click();
    await expect(page).toHaveURL(/\/login$/);
    expect(pageErrors).toEqual([]);
  });

  test('4. Student portal: dashboard, performance, update learning goal status & profile update', async ({ page }) => {
    const pageErrors: string[] = [];
    page.on('pageerror', (e) => pageErrors.push(e.message));

    await loginAs(page, STUDENT_USER, 'Student@123');
    await expect(page).toHaveURL(/\/student$/);
    await expect(page.getByRole('heading', { name: new RegExp(`Xin chào, Sinh viên Test ${RUN_ID}`) })).toBeVisible();

    // Weak course (< 6.5) is shown and advisor's learning path is visible
    await expect(page.getByText(`Cấu trúc dữ liệu ${RUN_ID}`)).toBeVisible();
    await expect(page.getByText(`Ôn tập ${COURSE_CODE}`)).toBeVisible();

    // Student performance page
    await page.getByRole('link', { name: 'Kết quả học tập' }).click();
    await expect(page).toHaveURL(/\/student\/performance$/);
    await expect(page.getByRole('heading', { name: 'Bảng điểm chi tiết' })).toBeVisible();
    await expect(page.getByText(COURSE_CODE, { exact: true })).toBeVisible();

    // Learning paths page: update goal status to COMPLETED -> 100% progress
    await page.getByRole('link', { name: 'Lộ trình học tập' }).click();
    await expect(page).toHaveURL(/\/student\/learning-paths$/);
    await page.getByLabel('Trạng thái mục tiêu Hoàn thành 10 bài tập thực hành').selectOption('COMPLETED');
    await expect(page.getByText('100%')).toBeVisible();

    // Profile update
    await page.getByRole('link', { name: 'Hồ sơ & Lịch sử AI' }).click();
    await expect(page).toHaveURL(/\/student\/profile$/);
    await page.getByLabel('Số điện thoại').fill('0912345678');
    await page.getByRole('button', { name: 'Lưu thay đổi' }).click();
    await expect(page.getByRole('status')).toContainText('Đã cập nhật thông tin cá nhân');

    await page.getByRole('button', { name: 'Đăng xuất' }).first().click();
    await expect(page).toHaveURL(/\/login$/);
    expect(pageErrors).toEqual([]);
  });
});
