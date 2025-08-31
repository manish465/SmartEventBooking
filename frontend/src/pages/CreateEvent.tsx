import { useState } from "react";
import axios from "axios";

export default function CreateEvent() {
  const [title, setTitle] = useState("");
  const [desc, setDesc] = useState("");
  const [total, setTotal] = useState(100);
  const [startAt, setStartAt] = useState("");
  const [endAt, setEndAt] = useState("");
  const [img, setImg] = useState<File | null>(null);

  const submit = async () => {
    const data = new Blob(
      [
        JSON.stringify({
          title,
          description: desc,
          totalSeats: Number(total),
          startAt,
          endAt,
        }),
      ],
      { type: "application/json" }
    );

    const form = new FormData();
    form.append("organizerUsername", "manish"); // later from JWT
    form.append("data", data);
    if (img) form.append("image", img);

    await axios.post("http://localhost:8082/api/events", form, {
      headers: { "Content-Type": "multipart/form-data" },
    });
    alert("Event created");
  };

  return (
    <div>
      <input
        placeholder="Title"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
      />
      <textarea
        placeholder="Description"
        value={desc}
        onChange={(e) => setDesc(e.target.value)}
      />
      <input
        type="number"
        value={total}
        onChange={(e) => setTotal(parseInt(e.target.value))}
      />
      <input
        type="datetime-local"
        value={startAt}
        onChange={(e) => setStartAt(e.target.value)}
      />
      <input
        type="datetime-local"
        value={endAt}
        onChange={(e) => setEndAt(e.target.value)}
      />
      <input
        type="file"
        onChange={(e) => setImg(e.target.files?.[0] ?? null)}
      />
      <button onClick={submit}>Create</button>
    </div>
  );
}
