import { Component, inject } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';
import { environment } from '@environments/environment';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-report-generator',
  templateUrl: './report-generator.component.html',
  styleUrls: ['./report-generator.component.scss'],
  standalone: false
})
export class ReportGeneratorComponent {
  private fb = inject(FormBuilder);
  private toastr = inject(ToastrService);

  reportForm: FormGroup;
  reportTypes = [
    { value: 'ISSUED_BOOKS', label: 'Issued Books' },
    { value: 'RETURNED_BOOKS', label: 'Returned Books' },
    { value: 'OVERDUE_BOOKS', label: 'Overdue Books' },
    { value: 'FINE_REPORT', label: 'Fine Report' }
  ];

  constructor() {
    const today = new Date();
    const startOfMonth = new Date(today.getFullYear(), today.getMonth(), 1);
    this.reportForm = this.fb.group({
      reportType: ['ISSUED_BOOKS'],
      startDate: [startOfMonth],
      endDate: [today]
    });
  }

  exportExcel(): void {
    const { reportType, startDate, endDate } = this.reportForm.value;
    const url = `${environment.apiUrl}/api/reports/export/${reportType}?startDate=${this.formatDate(startDate)}&endDate=${this.formatDate(endDate)}`;
    window.open(url, '_blank');
    this.toastr.success('Report downloaded');
  }

  private formatDate(date: Date): string {
    const d = new Date(date);
    return d.toISOString().split('T')[0];
  }
}
