import React, { useEffect, useState } from 'react';
import axios from 'axios';

function NotificationsPage() {
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    axios
      .get('/api/notifications')
      .then(response => {
        setNotifications(response.data);
      })
      .catch(error => {
        console.error('Erreur lors de la récupération des notifications :', error);
      });
  }, []);

  return (
    <div>
      <h1>Notifications</h1>
      {notifications.length > 0 ? (
        notifications.map(notification => (
          <div key={notification.id}>
            <h2>{notification.title}</h2>
            <p>{notification.message}</p>
            <hr />
          </div>
        ))
      ) : (
        <p>Aucune notification disponible.</p>
      )}
    </div>
  );
}

export default NotificationsPage;
