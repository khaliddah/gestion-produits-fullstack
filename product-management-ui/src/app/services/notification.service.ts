import { Injectable } from '@angular/core';
import { Observable, startWith, Subject, switchMap, timer } from 'rxjs';


export type NotificationType = 'success' | 'error';

export interface Notification {
  message: string;
  type: NotificationType;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private notificationSubject = new Subject<Notification | null>();
  
  public notification$: Observable<Notification | null> = this.notificationSubject.asObservable();

  private notificationTimer: any;

  public showSuccess(message: string): void {
    this.show(message, 'success');
  }

  public showError(message: string): void {
    this.show(message, 'error');
  }

  private show(message: string, type: NotificationType): void {
    if (this.notificationTimer) {
      clearTimeout(this.notificationTimer);
    }

    this.notificationSubject.next({ message, type });

    this.notificationTimer = setTimeout(() => {
      this.clearNotification();
    }, 4000);
  }

  public clearNotification(): void {
    this.notificationSubject.next(null);
  }
}
