import { Directive, Input, Output, EventEmitter, OnInit, OnDestroy } from '@angular/core';
import { NgModel } from '@angular/forms';
import { Subject, Subscription, debounceTime, distinctUntilChanged } from 'rxjs';

@Directive({
  selector: '[appDebounceSearch]',
  providers: [NgModel]
})
export class DebounceSearchDirective implements OnInit, OnDestroy {
  @Input() debounceTime = 400;
  @Output() debounceSearch = new EventEmitter<string>();

  private searchSubject = new Subject<string>();
  private subscription?: Subscription;

  constructor(private ngModel: NgModel) {}

  ngOnInit(): void {
    this.subscription = this.searchSubject.pipe(
      debounceTime(this.debounceTime),
      distinctUntilChanged()
    ).subscribe(value => {
      this.debounceSearch.emit(value);
    });

    this.ngModel.valueChanges?.subscribe(value => {
      this.searchSubject.next(value);
    });
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
  }
}
