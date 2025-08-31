import axios from "axios";

export default function BookButton({ eventId }: { eventId: number }) {
  const book = async () => {
    await axios.post("http://localhost:8082/api/bookings", {
      eventId,
      seats: 1,
      username: "manish", // later from JWT
    });
    alert("Booked");
  };
  return <button onClick={book}>Book</button>;
}
