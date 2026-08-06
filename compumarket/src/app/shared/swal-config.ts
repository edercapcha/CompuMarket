import Swal from 'sweetalert2';

export const MySwal = Swal.mixin({
  background: '#111',
  color: '#CCC',
  confirmButtonColor: '#00D4FF',
  cancelButtonColor: '#2A2A2A',
  iconColor: '#555',
  customClass: {
    popup: 'swal-dark-popup',
    title: 'swal-dark-title',
    confirmButton: 'swal-confirm-btn',
  }
});