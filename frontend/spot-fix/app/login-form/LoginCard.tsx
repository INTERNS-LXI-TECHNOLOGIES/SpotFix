"use client"

import { useState } from "react";
import { useRouter } from "next/navigation";
import style from "./LoginCard.module.css";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const GOOGLE_AUTH_URL = `${API_BASE_URL}/oauth2/authorization/google`;

export default function LoginCard({ onSend }: any) {
  const router = useRouter();
  const [username, setUserName] = useState("");
  const [password, setPassword] = useState("");

  const handleGoogleLogin = (event?: any) => {
    event?.preventDefault();
    window.location.href = GOOGLE_AUTH_URL;
  };

  const handleLogin = async (username: string, password: string) => {
    if (username.trim() === "" || password.trim() === "") {
      alert("please enter username and password");
      return;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/api/authenticate`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          username,
          password,
          rememberMe: false,
        }),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || "Invalid username or password");
      }

      const data = await response.json();
      const token = data.id_token || data.idToken;

      if (!token) {
        throw new Error("Authentication token missing from server response");
      }

      localStorage.setItem("jhi-auth-token", token);
      router.push("/home-page");
    } catch (error) {
      alert(error instanceof Error ? error.message : "Login failed");
    }
  };

  return (
    <div className={style.container}>
      <div className={style.logo}>Smart Civic</div>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          handleLogin(username, password);
        }}
      >
        <input
          className={style.input}
          type="text"
          name="username"
          placeholder="enter username"
          onChange={(e) => setUserName(e.target.value)}
        />

        <input
          className={style.input}
          type="password"
          name="password"
          placeholder="enter Password"
          onChange={(e) => setPassword(e.target.value)}
        />

        <input className={style.loginBtn} type="submit" value="Enter" />
        <input className={style.resetBtn} type="reset" value="Clear" />

        <div className={style.or}>OR</div>
        <a href={GOOGLE_AUTH_URL} className={style.google} onClick={handleGoogleLogin}>
          Continue with Google
        </a>

        <a href="./signup-page" className={style.signup}>Sign up</a>
        <a href="./home-page" className={style.home}>Home</a>
      </form>
    </div>
  );
}