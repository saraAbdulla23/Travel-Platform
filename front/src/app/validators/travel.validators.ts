import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const travelDateValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const startDate = control.get('startDate')?.value;
  const endDate = control.get('endDate')?.value;

  if (!startDate || !endDate) return null;

  const start = new Date(startDate);
  const end = new Date(endDate);

  const errors: any = {};

  // ❌ End must be after start
  if (end <= start) {
    errors.endBeforeStart = true;
  }

  // ❌ Start cannot be in the past
  const today = new Date();
  today.setHours(0, 0, 0, 0);

  if (start < today) {
    errors.startInPast = true;
  }

  return Object.keys(errors).length ? errors : null;
};