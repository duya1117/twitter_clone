import { useEffect } from "react";
import useCommentStore from "../../store/commentStore";
import CommentItem from "./CommentItem";

const CommentList = ({ postId }) => {
  const { fetchComments, commentsByPost, error } = useCommentStore();
  const comments = commentsByPost[postId] || [];

  useEffect(() => {
    if (!postId) return;
    fetchComments(postId);
  }, [postId]);

  return (
    <div className="space-y-3 mt-4">
      {comments.map((comment) => (
        <CommentItem key={comment.id} comment={comment} error={error} />
      ))}
    </div>
  );
};

export default CommentList;
