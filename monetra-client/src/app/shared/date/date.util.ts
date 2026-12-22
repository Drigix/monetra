
export class DateUtil {

  static simpleDateFormatter(date: Date): string {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  static getFirstDayOfMonth(date: Date): string {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = '01';

    return `${year}-${month}-${day}`;
  }

  static getLastDayOfMonth(date: Date): string {
    const year = date.getFullYear();
    const month = date.getMonth() + 1;
    const lastDay = new Date(year, month, 0).getDate().toString().padStart(2, '0');

    return `${year}-${month.toString().padStart(2, '0')}-${lastDay}`;
  }

  /** Formats the month of the date as yyyy-MM. */
  static toYearMonth(date: Date): string {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');

    return `${year}-${month}`;
  }

  /** Parses yyyy-MM into the first day of that month (local time). */
  static fromYearMonth(yearMonth: string): Date {
    const [year, month] = yearMonth.split('-').map(Number);

    return new Date(year, month - 1, 1);
  }

  static fromIsoDate(isoDate: string): Date {
    const [year, month, day] = isoDate.split('-').map(Number);

    return new Date(year, month - 1, day);
  }
}
