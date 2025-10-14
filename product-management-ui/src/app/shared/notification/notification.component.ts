import { Component, OnInit } from '@angular/core';
import { Observable } from 'rxjs';
import { NotificationService, Notification } from 'src/app/services/notification.service';

@Component({
  selector: 'app-notification',
  templateUrl: './notification.component.html',
  styleUrls: ['./notification.component.css']
})
export class NotificationComponent implements OnInit{
  notification$!: Observable<Notification | null>;

  constructor(private notificationService: NotificationService) {}

  ngOnInit(): void {
    this.notification$ = this.notificationService.notification$;
  }

  closeNotification(): void {
    this.notificationService.clearNotification();
  }
}
